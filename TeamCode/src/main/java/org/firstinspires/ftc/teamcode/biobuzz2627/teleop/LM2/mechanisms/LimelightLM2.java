package org.firstinspires.ftc.teamcode.biobuzz2627.teleop.LM2.mechanisms;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

public class LimelightLM2 {
    // Declare drive motors
    Limelight3A limelight;
    int selectedPipeline = 1;
    private static final double KP = 0.014;
    private static final double KI = 0.0;
    private static final double KD = 0.0;

    private static final double ALIGN_THRESHOLD = 3.0;
    private static final double MAX_TURRET_POWER = 0.7;

    private double lastError = 0;
    private double integralSum = 0;
    private static final double MIDFIELD_POSITION = 0.0;

    // The robot must travel this far beyond midfield before the turret direction changes.
    // This prevents rapid switching when the robot is close to midfield.
    private static final double CROSSING_MARGIN = 0.15;

    private final ElapsedTime timer = new ElapsedTime();

    private Telemetry telemetry;
    private Gamepad gamepad2;

    private enum FieldSide {
        LEFT,
        RIGHT
    }
    private FieldSide fieldSide = FieldSide.LEFT;

    public void init(HardwareMap hardwareMap, Telemetry telemetry1, Gamepad gamepad) {
        gamepad2 = gamepad;
        telemetry = telemetry1;
        try {
            limelight = hardwareMap.get(Limelight3A.class, "limelight");
        } catch (Exception exception) {
            limelight = null;
            telemetry.addLine("WARNING: Limelight not found");
        }

    }

    public void resetTimer() {
        timer.reset();
    }

    public void setSelectedPipeline() {
        if (gamepad2.left_trigger > 0.2) {
            selectedPipeline = 0;
        } else if (gamepad2.right_trigger > 0.2) {
            selectedPipeline = 1;
        }
        if (limelight != null) {
            limelight.pipelineSwitch(selectedPipeline);
        }

        telemetry.addLine("BIOBUZZ Automatic Turret");
        telemetry.addData("Pipeline", getPipelineName(selectedPipeline));
        telemetry.addData("Initial field side", fieldSide);
        telemetry.addLine();
        telemetry.addLine("Gamepad 2 left trigger: Blue");
        telemetry.addLine("Gamepad 2 right trigger: Red");
        telemetry.addLine("Press PLAY when ready");
        telemetry.update();
    }

    public void start() {
        if (limelight != null) {
            limelight.start();
        }
    }

    public void stop() {
        if (limelight != null) {
            limelight.stop();
        }
    }

    /** Returns the motor power the OpMode should apply to its initialized turret. */
    public double updateTurretTracking() {

        if (limelight == null) {
            telemetry.addData("Limelight", "Not connected");
            return 0;
        }

        LLResult result = limelight.getLatestResult();

        if (result == null || !result.isValid()) {
            /*
             * Do not change fieldSide when localization is lost.
             * The robot remembers its last confirmed side.
             */
            telemetry.addData("Pipeline", getPipelineName(selectedPipeline));
            telemetry.addData("Limelight", "No valid target");
            telemetry.addData("Field side", fieldSide);
            return 0;
        }

        Pose3D botPose = result.getBotpose();

        updateFieldSide(botPose);

        double targetError = -result.getTx();

        double deltaTime = Math.max(
                0.001,
                timer.seconds()
        );

        timer.reset();

        telemetry.addData("Pipeline", getPipelineName(selectedPipeline));
        telemetry.addData("Limelight TX", "%.2f", result.getTx());
        telemetry.addData("Target error", "%.2f", targetError);
        telemetry.addData("Field side", fieldSide);

        if (botPose != null) {
            double fieldX = botPose.getPosition().x;
            double fieldY = botPose.getPosition().y;

            telemetry.addData("Field X", "%.3f", fieldX);
            telemetry.addData("Field Y", "%.3f", fieldY);
        } else {
            telemetry.addData("Robot pose", "Unavailable");
        }

        if (Math.abs(targetError) <= ALIGN_THRESHOLD) {
            integralSum = 0;
            lastError = targetError;

            telemetry.addData("Turret", "Aligned");
            return 0;
        }

        double derivative =
                (targetError - lastError) / deltaTime;

        integralSum += targetError * deltaTime;

        double trackingPower =
                (KP * targetError)
                        + (KI * integralSum)
                        + (KD * derivative);

        /*
         * Automatically reverse the turret command after
         * the robot crosses midfield.
         */
        double fieldDirection;

        if (fieldSide == LimelightLM2.FieldSide.LEFT) {
            fieldDirection = 1.0;
        } else {
            fieldDirection = -1.0;
        }

        double turretPower =
                fieldDirection * trackingPower;

        turretPower = clip(
                turretPower,
                -MAX_TURRET_POWER,
                MAX_TURRET_POWER
        );

        telemetry.addData("Turret direction", fieldDirection);
        telemetry.addData("Turret power", "%.2f", turretPower);

        lastError = targetError;
        return turretPower;
    }

    private void updateFieldSide(Pose3D botPose) {

        if (botPose == null) {
            return;
        }

        double fieldPosition = botPose.getPosition().y;

        if (fieldSide == LimelightLM2.FieldSide.LEFT
                && fieldPosition
                > MIDFIELD_POSITION + CROSSING_MARGIN) {

            fieldSide = LimelightLM2.FieldSide.RIGHT;
            resetTurretPID();

        } else if (fieldSide == LimelightLM2.FieldSide.RIGHT
                && fieldPosition
                < MIDFIELD_POSITION - CROSSING_MARGIN) {

            fieldSide = LimelightLM2.FieldSide.LEFT;
            resetTurretPID();
        }
    }

    private void resetTurretPID() {
        integralSum = 0;
        lastError = 0;
        timer.reset();
    }

    private double clip(
            double value,
            double minimum,
            double maximum
    ) {
        return Math.max(
                minimum,
                Math.min(maximum, value)
        );
    }
    private String getPipelineName(int pipeline) {

        if (pipeline == 0) {
            return "Pipeline 0: Blue";
        }

        if (pipeline == 1) {
            return "Pipeline 1: Red";
        }

        return "Pipeline " + pipeline;
    }

}

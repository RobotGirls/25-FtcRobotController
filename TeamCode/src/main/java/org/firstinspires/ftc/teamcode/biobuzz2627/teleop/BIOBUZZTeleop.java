package org.firstinspires.ftc.teamcode.biobuzz2627.teleop;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

@TeleOp(name = "BIOBUZZ TELEOP")
public class BIOBUZZTeleop extends LinearOpMode {

    /* Declare OpMode members. */
    public DcMotor frontLeft = null;
    public DcMotor frontRight = null;
    public DcMotor backRight = null;
    public DcMotor backLeft = null;

    //    private DcMotor shooterSmall;
//    private DcMotor shooterBig;
    private DcMotor intake;
    private Limelight3A limelight;
    private DcMotor turret;
//    public DcMotor transfer;

    private final int ALIGN_THRESHOLD = 3;
    private double lastError = 0;

    // Update these values after tuning them
    private double derivative;
    private double integralSum = 0;

    private double Kp = 0.014; // Tx range is 0 to 26 --> at max offset 26, when Kp is 0.02, speed is half power
    private double Ki = 0;
    private double Kd = 0;

    public enum FlywheelState {
        ON,
        OFF    }

    BIOBUZZTeleop.FlywheelState flywheelState = BIOBUZZTeleop.FlywheelState.OFF;

    @Override
    public void runOpMode() {

        // Define and Initialize Motors
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backRight = hardwareMap.get(DcMotor.class, "backRight");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");

        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);

        // Safely fetch hardware from hardwareMap. Using try/catch prevents the app
        // from crashing on the Driver Station if a motor or camera is unplugged.
        try {
            turret = hardwareMap.get(DcMotor.class, "turret");
        } catch (Exception e) {
            // If the turret motor is missing/unplugged, catch the error and log a warning
            telemetry.addData("Turret Warning", "turret motor not found");
        }

        try {
            limelight = hardwareMap.get(Limelight3A.class, "limelight");
        } catch (Exception e) {
            // If the Limelight camera is missing/unplugged, catch the error and log a warning
            telemetry.addData("Limelight Warning", "limelight camera not found");
        }

        // Set telemetry update interval to 11ms (~90Hz) for real-time Limelight feedback
        telemetry.setMsTransmissionInterval(11);

        // Limelight Pipeline Mapping:
        // Pipeline 0: BLUE Alliance (Audience & Opposite AprilTags 38-45)
        // Pipeline 1: RED Alliance  (Audience & Opposite AprilTags 30-37)
        int selectedPipeline = 1; // default is red

        // Selection during Init phase
        while (opModeInInit()) {
            if (gamepad2.right_trigger > 0.2 && gamepad1.right_trigger > gamepad1.left_trigger) {
                selectedPipeline = 1; // Red Alliance
            } else if (gamepad2.left_trigger > 0.2 && gamepad1.left_trigger > gamepad1.right_trigger) {
                selectedPipeline = 0; // Blue Alliance
            }

            if (limelight != null) {
                limelight.pipelineSwitch(selectedPipeline);
            }

            telemetry.addData("Pipeline", getPipelineName(selectedPipeline));
            telemetry.addData("Triggers", "L: %.2f | R: %.2f", gamepad1.left_trigger, gamepad1.right_trigger);
            telemetry.addLine("Gamepad 1 Controls (Init):");
            telemetry.addLine("  Left Trigger  -> pipeline 0: blue");
            telemetry.addLine("  Right Trigger -> pipeline 1: red");
            telemetry.addData(">", "Press PLAY to start match.");
            telemetry.update();
        }

        if (limelight != null) {
            limelight.start();
        }

//        shooterSmall = hardwareMap.get(DcMotor.class, "shooterSmall");
//        shooterBig = hardwareMap.get(DcMotor.class, "shooterBig");
//        transfer = hardwareMap.get(DcMotor.class, "transfer");
        intake = hardwareMap.get(DcMotor.class, "intake");

//        shooterSmall.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
//        shooterBig.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {
            double y = -gamepad1.left_stick_y; // Remember, Y stick value is reversed
            double x = gamepad1.left_stick_x * 1.1; // Counteract imperfect strafing
            double rx = gamepad1.right_stick_x;

            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);
            double frontLeftPower = (y + x + rx) / denominator;
            double backLeftPower = (y - x + rx) / denominator;
            double frontRightPower = (y - x - rx) / denominator;
            double backRightPower = (y + x - rx) / denominator;

            frontLeft.setPower(0.8 * frontLeftPower);
            backLeft.setPower(0.8 * backLeftPower);
            frontRight.setPower(0.8 * frontRightPower);
            backRight.setPower(0.8 * backRightPower);

            if (gamepad2.left_bumper) {
                intake.setPower(1);
            } else if (gamepad2.right_bumper) {
                intake.setPower(-1);
            } else {
                intake.setPower(0);
            }

//            if (gamepad2.x) {
//                transfer.setPower(1);
//            } else if (gamepad2.y) {
//                transfer.setPower(-1);
//            } else {
//                intake.setPower(0);
//            }

//            if (gamepad2.a) {
//                shooterSmall.setPower(0.3);
//                shooterBig.setPower(-0.35);
//            } else if (gamepad2.b) {
//                shooterSmall.setPower(-0.35);
//                shooterBig.setPower(0.3);
//            } else {
//                shooterBig.setPower(0);
//                shooterSmall.setPower(0);
//            }

            updateTurretTracking(selectedPipeline);

            telemetry.update();
        }

        if (limelight != null) {
            limelight.stop();
        }

        sleep(50);
    }
    private void updateTurretTracking(int selectedPipeline) {
        if (limelight != null) {
            LLResult result = limelight.getLatestResult();

            if (result != null && result.isValid()) {
                Pose3D botpose = result.getBotpose();

                telemetry.addData("Pipeline", getPipelineName(selectedPipeline));
                telemetry.addData("tx", result.getTx());
                telemetry.addData("txnc", result.getTxNC());
                telemetry.addData("ty", result.getTy());
                telemetry.addData("tync", result.getTyNC());

                if (botpose != null) {
                    telemetry.addData("Botpose", botpose.toString());
                }

                double targetError = -1 * result.getTx();
                ElapsedTime timer = new ElapsedTime();

                if (Math.abs(targetError) > ALIGN_THRESHOLD) {
                    derivative = (targetError - lastError)
                            / Math.max(0.001, timer.seconds());

                    integralSum += targetError * timer.seconds();

                    double power = (Kp * targetError)
                            + (Ki * integralSum)
                            + (Kd * derivative);

                    if (turret != null) {
                        turret.setPower(power);
                    }

                    lastError = targetError;

                } else {
                    if (turret != null) {
                        turret.setPower(0); // Aligned
                    }
                }

            } else {
                // Target not in view of Limelight
                if (turret != null) {
                    turret.setPower(gamepad1.right_stick_x);
                }

                telemetry.addData("Pipeline", getPipelineName(selectedPipeline));
                telemetry.addData("Limelight", "No target in view");
            }

        } else {
            if (turret != null) {
                turret.setPower(gamepad1.right_stick_x);
            }

            telemetry.addData("Limelight", "Camera not hardware mapped");
        }
    }
    private String getPipelineName(int pipeline) {
        switch (pipeline) {
            case 0:
                return "pipeline 0: blue";
            case 1:
                return "pipeline 1: red";
            default:
                return "pipeline " + pipeline + ": unknown";
        }
    }
}
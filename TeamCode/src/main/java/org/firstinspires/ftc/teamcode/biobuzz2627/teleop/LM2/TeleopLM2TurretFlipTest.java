package org.firstinspires.ftc.teamcode.biobuzz2627.teleop.LM2;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.biobuzz2627.teleop.LM2.mechanisms.IntakeLM2;
import org.firstinspires.ftc.teamcode.biobuzz2627.teleop.LM2.mechanisms.RobotHardwareLM2;

@Config
@TeleOp(name = "BIOBUZZ Turret Flip Test")
public class TeleopLM2TurretFlipTest extends LinearOpMode {

    /** Motor-shaft turns required for one complete turret revolution. */
    public static double TURRET_MOTOR_TURNS_PER_TURRET_TURN = 1.0;

    /** Start with low power and increase it only if the turret needs more power to move. */
    public static double TURRET_FLIP_POWER = 0.35;

    /** How close the encoder must be to its target before the movement is complete. */
    public static int TURRET_TOLERANCE_TICKS = 10;

    /** Stops powering the motor if a flip takes too long, such as when the turret is jammed. */
    public static double TURRET_FLIP_TIMEOUT_SECONDS = 3.0;

    private final RobotHardwareLM2 robot = new RobotHardwareLM2();
    private final IntakeLM2 intake = new IntakeLM2();
    private final ElapsedTime flipTimer = new ElapsedTime();

    private DcMotorEx turret;
    private int turretHalfTurnTicks;
    private boolean turretFlipped;
    private boolean previousFlipButton;
    private boolean flipInProgress;
    private boolean flipTimedOut;

    @Override
    public void runOpMode() {

        robot.init(hardwareMap);
        intake.init(hardwareMap, gamepad2);

        try {
            turret = hardwareMap.get(DcMotorEx.class, "turret");
            initializeTurretFlip();
        } catch (Exception exception) {
            turret = null;
            telemetry.addLine("WARNING: Turret motor not found");
        }

        telemetry.setMsTransmissionInterval(50);

        while (!isStarted() && !isStopRequested()) {
            telemetry.addLine("Gamepad 2 D-pad Up: toggle turret between 0 and 180 degrees");
            telemetry.addLine("Point the turret forward before pressing PLAY; that becomes 0 degrees.");
            if (turret != null) {
                telemetry.addData("Calculated half turn", "%d encoder ticks", turretHalfTurnTicks);
            }
            telemetry.update();
        }

        if (isStopRequested()) {
            return;
        }

        while (opModeIsActive()) {

            robot.drive(gamepad1);
            intake.controlIntake();

            updateTurretFlip();

            telemetry.update();
        }

        robot.stopDriveMotors();
        intake.stopIntake();
        if (turret != null) {
            turret.setPower(0);
        }
    }

    /**
     * Resets the encoder at the turret's starting direction and calculates the encoder target
     * for a half revolution. External gearing is included in the calculation.
     */
    private void initializeTurretFlip() {
        double motorTicksPerTurn = turret.getMotorType().getTicksPerRev();
        turretHalfTurnTicks = (int) Math.round(
                motorTicksPerTurn * TURRET_MOTOR_TURNS_PER_TURRET_TURN / 2.0);

        turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turret.setTargetPosition(0);
        turret.setTargetPositionTolerance(Math.max(1, TURRET_TOLERANCE_TICKS));
        turret.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        turret.setPower(0);
    }

    /**
     * Detects a new D-pad Up press and alternates the target between the starting position and
     * 180 degrees. Holding the button does not repeatedly change the target.
     */
    private void updateTurretFlip() {
        if (turret == null) {
            telemetry.addLine("Turret unavailable");
            return;
        }

        boolean flipButton = gamepad2.dpad_up;
        if (flipButton && !previousFlipButton) {
            if (turretHalfTurnTicks <= 0) {
                telemetry.addLine("Turret flip unavailable: motor encoder has no ticks/rev");
            } else {
                turretFlipped = !turretFlipped;
                turret.setTargetPosition(turretFlipped ? turretHalfTurnTicks : 0);
                turret.setTargetPositionTolerance(Math.max(1, TURRET_TOLERANCE_TICKS));
                turret.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                turret.setPower(Math.abs(TURRET_FLIP_POWER));
                flipTimer.reset();
                flipInProgress = true;
                flipTimedOut = false;
            }
        }
        previousFlipButton = flipButton;

        if (flipInProgress && !turret.isBusy()) {
            turret.setPower(0);
            flipInProgress = false;
        } else if (flipInProgress && flipTimer.seconds() >= TURRET_FLIP_TIMEOUT_SECONDS) {
            turret.setPower(0);
            flipInProgress = false;
            flipTimedOut = true;
        }

        telemetry.addLine("D-pad Up: flip turret");
        telemetry.addData("Turret direction", turretFlipped ? "OPPOSITE (180)" : "START (0)");
        telemetry.addData("Turret encoder", "%d / %d",
                turret.getCurrentPosition(), turret.getTargetPosition());
        telemetry.addData("Turret moving", flipInProgress);
        if (flipTimedOut) {
            telemetry.addLine("WARNING: Turret flip timed out; check for a jam or adjust tuning.");
        }
    }
}

package org.firstinspires.ftc.teamcode.biobuzz2627.isolatedPurePursuit;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * Minimal Pure Pursuit example with no Road Runner classes or Actions.
 *
 * <p>The path is the straight line (0, 0) -> (5, 0). Four drive encoders provide the only
 * localization, so this example intentionally handles forward motion only. On a straight line,
 * the Pure Pursuit circle/path intersection is simply LOOKAHEAD inches ahead of the robot,
 * limited to the endpoint.</p>
 *
 * <p>Keep this disabled until the motor names, motor directions, and INCHES_PER_TICK have been
 * checked for the robot. Test with the wheels raised first.</p>
 */
@Autonomous(name = "TEST: Isolated PP 5 inches", group = "Testing")
public final class IsolatedPurePursuitFiveInches extends LinearOpMode {
    // These match MecanumDrive. Change them if the active robot configuration differs.
    private static final String LEFT_FRONT_NAME = "frontLeft";
    private static final String LEFT_BACK_NAME = "backLeft";
    private static final String RIGHT_BACK_NAME = "backRight";
    private static final String RIGHT_FRONT_NAME = "frontRight";

    // Provisional calibration from a 45-inch measured move that telemetry reported as 5 inches:
    // 0.00225 * (45 / 5) = 0.02025. Replace this with an exact measured calibration later.
    private static final double INCHES_PER_TICK = 0.02025;

    private static final double PATH_END_X = 5.0;
    private static final double LOOKAHEAD = 2.0;
    private static final double END_TOLERANCE = 0.15;
    private static final double MAX_POWER = 0.25;
    private static final double MIN_POWER = 0.09;
    private static final double FOLLOW_KP = 0.18;
    private static final double TIMEOUT_SECONDS = 4.0;

    private DcMotorEx leftFront;
    private DcMotorEx leftBack;
    private DcMotorEx rightBack;
    private DcMotorEx rightFront;

    /** The complete isolated localizer needed for this one straight-line demonstration. */
    private static final class Pose {
        double x;
        double y;
        double heading;
    }

    @Override
    public void runOpMode() throws InterruptedException {
        leftFront = hardwareMap.get(DcMotorEx.class, LEFT_FRONT_NAME);
        leftBack = hardwareMap.get(DcMotorEx.class, LEFT_BACK_NAME);
        rightBack = hardwareMap.get(DcMotorEx.class, RIGHT_BACK_NAME);
        rightFront = hardwareMap.get(DcMotorEx.class, RIGHT_FRONT_NAME);

        // Positive power and positive encoder distance must both mean physically forward.
        leftFront.setDirection(DcMotorSimple.Direction.REVERSE);
        leftBack.setDirection(DcMotorSimple.Direction.REVERSE);
        rightBack.setDirection(DcMotorSimple.Direction.FORWARD);
        rightFront.setDirection(DcMotorSimple.Direction.FORWARD);

        for (DcMotorEx motor : motors()) {
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        telemetry.addLine("Raise the wheels for the first test.");
        telemetry.update();
        waitForStart();

        Pose pose = new Pose();
        ElapsedTime timer = new ElapsedTime();

        while (opModeIsActive() && timer.seconds() < TIMEOUT_SECONDS) {
            updateStraightLinePose(pose);

            double remaining = PATH_END_X - pose.x;
            if (remaining <= END_TOLERANCE) {
                break;
            }

            // Pure Pursuit step: intersect the lookahead circle with our straight path.
            double closestPathX = clip(pose.x, 0, PATH_END_X);
            double lookaheadX = Math.min(PATH_END_X, closestPathX + LOOKAHEAD);

            // Controller step: drive toward the selected pursuit point.
            double followError = lookaheadX - pose.x;
            double power = clip(FOLLOW_KP * followError, MIN_POWER, MAX_POWER);
            setForwardPower(power);

            telemetry.addData("pose x (in)", "%.2f", pose.x);
            telemetry.addData("lookahead x (in)", "%.2f", lookaheadX);
            telemetry.addData("remaining (in)", "%.2f", remaining);
            telemetry.addData("power", "%.2f", power);
            telemetry.update();
            sleep(10);
        }

        stopDrive();
        updateStraightLinePose(pose);
        telemetry.addData("final x (in)", "%.2f", pose.x);
        telemetry.addData("result", pose.x >= PATH_END_X - END_TOLERANCE
                ? "Reached endpoint" : "Stopped by timeout");
        telemetry.update();
        sleep(1000);
    }

    private void updateStraightLinePose(Pose pose) {
        double averageTicks = (leftFront.getCurrentPosition()
                + leftBack.getCurrentPosition()
                + rightBack.getCurrentPosition()
                + rightFront.getCurrentPosition()) / 4.0;

        pose.x = averageTicks * INCHES_PER_TICK;
        pose.y = 0;
        pose.heading = 0;
    }

    private void setForwardPower(double power) {
        for (DcMotorEx motor : motors()) {
            motor.setPower(power);
        }
    }

    private void stopDrive() {
        setForwardPower(0);
    }

    private DcMotorEx[] motors() {
        return new DcMotorEx[] {leftFront, leftBack, rightBack, rightFront};
    }

    private static double clip(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}

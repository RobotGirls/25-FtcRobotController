package org.firstinspires.ftc.teamcode.biobuzz2627.teleop.LM2.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class RobotHardwareLM2 {
    // Declare drive motors
    public DcMotor frontLeft = null;
    public DcMotor frontRight = null;
    public DcMotor backLeft = null;
    public DcMotor backRight = null;

   public boolean initialized = false;

    public void init(HardwareMap hardwareMap) {

        // Define and Initialize Motors using the exact names from the
        // Driver Station config
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        backRight = hardwareMap.get(DcMotor.class, "backRight");

        // Set motor directions (Adjust based on your physical robot's gearing)
        frontLeft.setDirection(DcMotor.Direction.FORWARD);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backRight.setDirection(DcMotor.Direction.REVERSE);


        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        configureDriveMotor(frontLeft);
        configureDriveMotor(frontRight);
        configureDriveMotor(backLeft);
        configureDriveMotor(backRight);

        // Set all motors to run without encoders for TeleOp
        //setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        initialized = true;

    }

    private void configureDriveMotor(DcMotor motor) {
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setPower(0);
    }

    public void drive(Gamepad gamepad1) {

        if (initialized) {
            double forward = -gamepad1.left_stick_y;
            double strafe = gamepad1.left_stick_x * 1.1;
            double turn = gamepad1.right_stick_x;

            double denominator = Math.max(
                    Math.abs(forward) + Math.abs(strafe) + Math.abs(turn),
                    1.0
            );

            double frontLeftPower =
                    (forward + strafe + turn) / denominator;

            double backLeftPower =
                    (forward - strafe + turn) / denominator;

            double frontRightPower =
                    (forward - strafe - turn) / denominator;

            double backRightPower =
                    (forward + strafe - turn) / denominator;

            double driveSpeed = 0.8;

            frontLeft.setPower(driveSpeed * frontLeftPower);
            backLeft.setPower(driveSpeed * backLeftPower);
            frontRight.setPower(driveSpeed * frontRightPower);
            backRight.setPower(driveSpeed * backRightPower);
        }

    }

    public void stopDriveMotors() {

        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);

    }


}

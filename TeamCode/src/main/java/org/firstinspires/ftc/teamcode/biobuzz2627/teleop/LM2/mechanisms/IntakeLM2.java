package org.firstinspires.ftc.teamcode.biobuzz2627.teleop.LM2.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class IntakeLM2 {

    DcMotor intake;

    HardwareMap hwMap;

    Gamepad gamepad2;

    public void init(HardwareMap hardwareMap, Gamepad gamepad) {
        hwMap = hardwareMap;
        gamepad2 = gamepad;

        intake = hardwareMap.get(DcMotor.class, "intake");

        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake.setPower(0);

    }

    public void controlIntake() {

        if (gamepad2.left_bumper) {
            intake.setPower(1.0);
        } else if (gamepad2.right_bumper) {
            intake.setPower(-1.0);
        } else {
            intake.setPower(0);
        }
    }

    public void stopIntake() {
        intake.setPower(0);
    }
}

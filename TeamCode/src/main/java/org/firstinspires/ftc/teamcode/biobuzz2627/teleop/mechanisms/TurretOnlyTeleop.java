package org.firstinspires.ftc.teamcode.biobuzz2627.teleop.mechanisms;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name = "Turret TELEOP", group = "Test")
public class TurretOnlyTeleop extends LinearOpMode {

    @Override
    public void runOpMode() {

        DcMotor turret = hardwareMap.get(DcMotor.class, "turret");

        telemetry.addData(">", "Turret Only TeleOp Ready. Press PLAY.");
        telemetry.update();

        waitForStart();

        // Run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {

            double power = gamepad2.right_stick_x * 0.5; // Manual joystick control (scaled to 50%)
            turret.setPower(power);

            telemetry.addData("Turret Power", power);
            telemetry.update();
        }

        turret.setPower(0);
    }
}

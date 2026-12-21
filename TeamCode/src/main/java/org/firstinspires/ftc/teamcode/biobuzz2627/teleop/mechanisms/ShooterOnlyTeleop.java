package org.firstinspires.ftc.teamcode.biobuzz2627.teleop.mechanisms;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name = "Shooter TELEOP", group = "Test")
public class ShooterOnlyTeleop extends LinearOpMode {

    @Override
    public void runOpMode() {

        DcMotor shooter = hardwareMap.get(DcMotor.class, "shooter");
        shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        telemetry.addData(">", "Shooter Only TeleOp Ready. Press PLAY.");
        telemetry.update();

        waitForStart();

        // Run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {

            if (gamepad2.a) {
                shooter.setPower(0.4);
            } else if (gamepad2.b) {
                shooter.setPower(-0.4);
            } else {
                shooter.setPower(0);
            }

            telemetry.addData("Shooter Power", shooter.getPower());
            telemetry.update();
        }

        shooter.setPower(0);
    }
}

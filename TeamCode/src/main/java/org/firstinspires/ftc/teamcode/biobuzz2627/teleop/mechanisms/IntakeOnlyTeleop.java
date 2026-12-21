package org.firstinspires.ftc.teamcode.biobuzz2627.teleop.mechanisms;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name = "Intake TELEOP", group = "Test")
public class IntakeOnlyTeleop extends LinearOpMode {

    @Override
    public void runOpMode() {

        DcMotor intake = hardwareMap.get(DcMotor.class, "intake");
        intake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        telemetry.addData(">", "Intake Only TeleOp Ready. Press PLAY.");
        telemetry.update();

        waitForStart();

        // Run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {

            if (gamepad2.left_bumper) {
                intake.setPower(1.0);
            } else if (gamepad2.right_bumper) {
                intake.setPower(-1.0);
            } else {
                intake.setPower(0);
            }

            telemetry.addData("Intake Power", intake.getPower());
            telemetry.update();
        }

        intake.setPower(0);
    }
}

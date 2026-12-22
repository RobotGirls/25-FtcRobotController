package org.firstinspires.ftc.teamcode.biobuzz2627.teleop.mechanisms;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name = "Transfer TELEOP", group = "Test")
public class TransferOnlyTeleop extends LinearOpMode {

    @Override
    public void runOpMode() {

        DcMotor transfer = hardwareMap.get(DcMotor.class, "transfer");
        transfer.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        telemetry.addData(">", "Transfer Only TeleOp Ready. Press PLAY.");
        telemetry.update();

        waitForStart();

        // Run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {

            if (gamepad2.x || gamepad2.a) {
                transfer.setPower(0.7);
            } else if (gamepad2.y || gamepad2.b) {
                transfer.setPower(-0.7);
            } else {
                transfer.setPower(0);
            }

            telemetry.addData("Transfer Power", transfer.getPower());
            telemetry.update();
        }

        transfer.setPower(0);
    }
}

package org.firstinspires.ftc.teamcode.biobuzz2627.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.biobuzz2627.mechCode.TransferPurePursuit;

@TeleOp(name = "Transfer TELEOP")
public class TransferOnlyTeleop extends LinearOpMode {

    @Override
    public void runOpMode() {

        DcMotor transfer;

        transfer = hardwareMap.get(DcMotor.class, "transfer");


        waitForStart();

        // Run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {

            if (gamepad2.a) {
                transfer.setPower(0.7);
            } else if (gamepad2.b) {
                transfer.setPower(-0.7);
            } else {
                transfer.setPower(0);
            }
        }

    }
}

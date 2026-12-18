package org.firstinspires.ftc.teamcode.biobuzz2627.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.biobuzz2627.mechCode.TransferPurePursuit;

@TeleOp(name = "Transfer TELEOP")
public class TransferOnlyTeleop extends LinearOpMode {

    @Override
    public void runOpMode() {

        TransferPurePursuit transfer = new TransferPurePursuit(hardwareMap, telemetry);

        waitForStart();

        // Run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {

            if (gamepad2.a) {
                transfer.startTransfer();
            } else if (gamepad2.b) {
                transfer.stop();
            }


            sleep(50);
        }

    }
}

package org.firstinspires.ftc.teamcode.biobuzz2627.teleop.mechanisms;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.biobuzz2627.mechCode.ShooterPurePursuit;

@TeleOp(name = "Shooter TELEOP", group = "Test")
public class ShooterOnlyTeleop extends LinearOpMode {

    @Override
    public void runOpMode() {

        ShooterPurePursuit shooter = new ShooterPurePursuit(hardwareMap, telemetry);

        telemetry.addData(">", "Shooter Only TeleOp Ready. Press PLAY.");
        telemetry.update();

        waitForStart();

        // Run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {

            if (gamepad2.a) {
                shooter.startShooting();
            } else if (gamepad2.b) {
                shooter.startOuttake();
            } else {
                shooter.stop();
            }

            shooter.addTelemetry();
            telemetry.update();
        }

        shooter.stop();
    }
}

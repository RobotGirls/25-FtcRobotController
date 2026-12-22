package org.firstinspires.ftc.teamcode.biobuzz2627.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name = "SHOOT ONLY BIOBUZZ Teleop ")
public class TeleopShooterOnly extends LinearOpMode {
        private DcMotor shooter;

        @Override
        public void runOpMode() {

            telemetry.addData(">", "Robot Ready.  Press Play.");
            telemetry.update();
            waitForStart();

            shooter = hardwareMap.get(DcMotor.class, "shooterSmall");

            // Send telemetry message to signify robot waiting;
            telemetry.addData(">", "Robot Ready.  Press START.");    //
            telemetry.update();

            // Wait for the game to start (driver presses START)
            waitForStart();

            // run until the end of the match (driver presses STOP)
            while (opModeIsActive()) {

                if (gamepad2.a) {
                        shooter.setPower(-0.3);
                    } else if (gamepad2.b) {
                        shooter.setPower(0.3);
                    } else {
                        shooter.setPower(0);
                    }
            }
    }
}

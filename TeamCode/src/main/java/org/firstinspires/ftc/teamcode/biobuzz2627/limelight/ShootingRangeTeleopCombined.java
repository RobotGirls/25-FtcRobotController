package org.firstinspires.ftc.teamcode.biobuzz2627.limelight;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "Shooting Range Teleop", group = "A")
public class ShootingRangeTeleopCombined extends LinearOpMode {
    private boolean isRed;
    private boolean autoAim = true;

    @Override
    public void runOpMode() {
        HardwareMapClass robot = new HardwareMapClass(hardwareMap, telemetry);

        while (opModeInInit()) {
            if (gamepad2.dpad_up) {
                isRed = false;
            } else if (gamepad2.dpad_down) {
                isRed = true;
            }
            telemetry.addData("Alliance", isRed ? "RED" : "BLUE");
            telemetry.addLine("Gamepad 2 dpad up/down selects alliance");
            telemetry.addLine("X toggles Limelight aiming after start");
            telemetry.update();
        }

        LimelightSensor limelight = new LimelightSensor(hardwareMap, telemetry, isRed);
        Shooter shooter = new Shooter(hardwareMap, telemetry);

        waitForStart();

        while (opModeIsActive()) {
            robot.drive(gamepad1);

            if (gamepad2.xWasPressed()) {
                autoAim = !autoAim;
                limelight.resetAimController();
            }

            boolean inShootingRange = false;
            if (autoAim) {
                boolean targetVisible = limelight.turretAdjustment(robot.turret);
                inShootingRange = targetVisible && limelight.isShootingValid();
                if (inShootingRange) {
                    shooter.setVelocity(limelight.getDistanceToTag());
                }
            } else {
                robot.turret.setPower(gamepad2.left_stick_x);
                if (gamepad2.a) {
                    shooter.setTargetVelocity(-1200);
                } else if (gamepad2.b) {
                    shooter.setTargetVelocity(-1350);
                }
            }

            telemetry.addData("Turret mode", autoAim ? "Limelight auto aim" : "Manual");
            telemetry.addData("In shooting range", inShootingRange);
            telemetry.update();
        }

        robot.turret.stop();
        limelight.stop();
    }
}

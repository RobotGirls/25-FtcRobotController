package org.firstinspires.ftc.teamcode.biobuzz2627.teleop.LM2;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.biobuzz2627.teleop.LM2.mechanisms.IntakeLM2;
import org.firstinspires.ftc.teamcode.biobuzz2627.teleop.LM2.mechanisms.LimelightLM2;
import org.firstinspires.ftc.teamcode.biobuzz2627.teleop.LM2.mechanisms.RobotHardwareLM2;
import org.firstinspires.ftc.teamcode.biobuzz2627.teleop.LM2.mechanisms.TurretLM2;

@TeleOp(name = "BIOBUZZ Automatic Turret")
public class TeleopLM2TurretFlipTest extends LinearOpMode {
    private final RobotHardwareLM2 robot = new RobotHardwareLM2();
    private final LimelightLM2 limelight = new LimelightLM2();
    private final TurretLM2 turret = new TurretLM2();
    private final IntakeLM2 intake = new IntakeLM2();

    @Override
    public void runOpMode() {

        robot.init(hardwareMap);
        limelight.init(hardwareMap, telemetry, gamepad2);
        turret.init(hardwareMap, telemetry);
        intake.init(hardwareMap, gamepad2);

        telemetry.setMsTransmissionInterval(50);

        while (!isStarted() && !isStopRequested()) {
            limelight.setSelectedPipeline();
        }

        if (isStopRequested()) {
            return;
        }

        limelight.start();
        limelight.resetTimer();

        while (opModeIsActive()) {

            robot.drive(gamepad1);
            intake.controlIntake();

            turret.setPower(limelight.updateTurretTracking());

            telemetry.update();
        }

        robot.stopDriveMotors();
        intake.stopIntake();
        turret.stopTurret();
        limelight.stop();
    }

}

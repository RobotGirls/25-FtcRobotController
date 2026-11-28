package org.firstinspires.ftc.teamcode.biobuzz2627.pinpointTurretTesting;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.acmerobotics.roadrunner.Pose2d;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.MecanumDrive;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;
import org.firstinspires.ftc.teamcode.biobuzz2627.hiveassist.Alliance;
import org.firstinspires.ftc.teamcode.biobuzz2627.hiveassist.FieldRelativeTurretAimer;
import org.firstinspires.ftc.teamcode.biobuzz2627.hiveassist.FieldSide;
import org.firstinspires.ftc.teamcode.biobuzz2627.hiveassist.HiveAimTarget;
import org.firstinspires.ftc.teamcode.biobuzz2627.hiveassist.HiveAssistConfig;
import org.firstinspires.ftc.teamcode.biobuzz2627.hiveassist.HiveTargetSelection;
import org.firstinspires.ftc.teamcode.biobuzz2627.hiveassist.LimelightHiveTargetTracker;
import org.firstinspires.ftc.teamcode.biobuzz2627.hiveassist.ManualMecanumDriver;
import org.firstinspires.ftc.teamcode.biobuzz2627.pinpointTurretTesting.limelight.LimelightShootingRange;

/**
 * Standalone Issue 41 turret test. Drivers move the mecanum robot manually while Pinpoint and the
 * turret encoder pre-aim at the selected Hive. Limelight selected-tag tx performs final PID
 * refinement when the selected AprilTag cluster enters view.
 */
@TeleOp(name = "Pinpoint + LL Turret", group = "Pure Pursuit")
public final class PinpointTurretTeleOp extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {

        // Sends telemetry to multiple locations at once - in our case, the DS or FTC Dashboard on a computer
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        HiveTargetSelection selection = new HiveTargetSelection();
        MecanumDrive drive = new MecanumDrive(
                hardwareMap, startingPose(selection.alliance()), MecanumDrive.LocalizerMode.PINPOINT);
        ManualMecanumDriver manualDriver = new ManualMecanumDriver(drive);

        LimelightHiveTargetTracker targetTracker = new LimelightHiveTargetTracker(
                hardwareMap.get(Limelight3A.class, "limelight"));
        FieldRelativeTurretAimer turretAimer = new FieldRelativeTurretAimer(
                hardwareMap.get(DcMotorEx.class, HiveAssistConfig.TURRET_MOTOR_NAME));

        targetTracker.start();
        try {
            // Keep turret power off during INIT. Physically point it robot-forward before INIT;
            // its motor encoder is zeroed by FieldRelativeTurretAimer's constructor.
            while (opModeInInit()) {
                drive.updatePoseEstimate();
                boolean changed = selection.updateAlliance(gamepad1);
                if (changed) {
                    drive.localizer.setPose(startingPose(selection.alliance()));
                    targetTracker.invalidate();
                }
                if (selection.updateSideFromBumpers(gamepad1)) {
                    targetTracker.invalidate();
                }
                targetTracker.update(selection);
                turretAimer.stop();
                showTelemetry(drive, selection, targetTracker, turretAimer, true);
                sleep(20);
            }
            if (isStopRequested()) return;

            while (opModeIsActive()) {
                drive.updatePoseEstimate();
                if (selection.updateSideFromBumpers(gamepad1)) {
                    targetTracker.invalidate();
                }
                targetTracker.update(selection);
                manualDriver.drive(gamepad1);

                Pose2d pose = drive.localizer.getPose();
                turretAimer.update(pose, pinpointReady(drive), selection, targetTracker);
                showTelemetry(drive, selection, targetTracker, turretAimer, false);
                idle();
            }
        } finally {
            manualDriver.stop();
            turretAimer.stop();
            targetTracker.stop();
        }
    }

    private void showTelemetry(MecanumDrive drive,
                               HiveTargetSelection selection,
                               LimelightHiveTargetTracker tracker,
                               FieldRelativeTurretAimer turret,
                               boolean inInit) {
        Pose2d pose = drive.localizer.getPose();
        HiveAimTarget target = HiveAimTarget.forSelection(selection.alliance(), selection.side());

        telemetry.addData("Alliance", "%s%s", selection.alliance(),
                inInit ? "  (X blue / B red)" : "  (locked after START)");
        telemetry.addData("Hive side", "%s  (LB alliance / RB far)",
                selection.side() == FieldSide.AUDIENCE ? "ALLIANCE" : "FAR");
        telemetry.addData("Aim point", "x %.1f, y %.1f in", target.fieldXIn, target.fieldYIn);
        telemetry.addData("Pinpoint", pinpointReady(drive) ? "READY" : "NOT READY");
        telemetry.addData("Field pose", "x %.1f, y %.1f, h %.1f°",
                pose.position.x + HiveAssistConfig.ROAD_RUNNER_FIELD_OFFSET_IN,
                pose.position.y + HiveAssistConfig.ROAD_RUNNER_FIELD_OFFSET_IN,
                Math.toDegrees(pose.heading.toDouble()));
        telemetry.addData("Drive", "manual mecanum");

        telemetry.addData("Turret mode", turret.mode());
        telemetry.addData("Turret angle", "current %.1f° / desired %.1f°",
                turret.currentTurretDegrees(), turret.desiredTurretDegrees());
        telemetry.addData("Field bearing", "%.1f°", turret.fieldBearingDegrees());
        telemetry.addData("Turret PID", "error %.2f° / power %.2f / trim %.2f°",
                turret.errorDegrees(), turret.commandedPower(), turret.visionTrimDegrees());
        telemetry.addData("Selected tag", tracker.selectedTagVisibleNow()
                ? "VISIBLE — ID " + tracker.lastTagId() : "not visible; Pinpoint pre-aim active");
        LimelightShootingRange.Measurement range = tracker.latestRange();
        if (range != null) {
            telemetry.addData("Limelight", "tx %.2f° / range %.2f m",
                    range.txDegrees(), range.distanceMeters());
        }

        if (!HiveAssistConfig.TURRET_AIMING_VERIFIED) {
            telemetry.addLine("TURRET LOCKED: verify zero, encoder sign, power sign, and gearing");
            telemetry.addLine("Then set HiveAssistConfig.TURRET_AIMING_VERIFIED = true");
        }
        if (inInit) {
            telemetry.addLine("Before INIT: point turret/shooter/Limelight robot-forward");
        }
        telemetry.update();
    }

    private static boolean pinpointReady(MecanumDrive drive) {
        return drive.localizer instanceof PinpointLocalizer
                && ((PinpointLocalizer) drive.localizer).isReady();
    }

    private static Pose2d startingPose(Alliance alliance) {
        return new Pose2d(
                HiveAssistConfig.startFieldX(alliance)
                        - HiveAssistConfig.ROAD_RUNNER_FIELD_OFFSET_IN,
                HiveAssistConfig.startFieldY(alliance)
                        - HiveAssistConfig.ROAD_RUNNER_FIELD_OFFSET_IN,
                Math.toRadians(HiveAssistConfig.startHeadingDegrees(alliance)));
    }
}

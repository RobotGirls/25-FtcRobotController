package org.firstinspires.ftc.teamcode.biobuzz2627.purePursuitAutos.hive;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

import java.util.List;

/**
 * Reads and classifies BIOBUZZ HIVE AprilTags from the Limelight 3A.
 *
 * <p>Pipeline 0 is expected to detect blue tags and pipeline 1 red tags. The detector rejects
 * tags belonging to the wrong alliance or requested viewing side, chooses the largest remaining
 * target, and uses its 3D roll to classify the CELL. Several matching frames are required before
 * an observation is returned to the autonomous.</p>
 */
public final class LimelightHiveDetector {
    private final Telemetry telemetry;
    private HiveAlliance alliance;
    private Limelight3A limelight;
    private HiveObservation.CellState lastCandidateState;
    private FieldSide lastCandidateSide;
    private int confirmationCount;

    /** Finds, configures, and starts the Limelight for the selected alliance. */
    public LimelightHiveDetector(HardwareMap hardwareMap, Telemetry telemetry,
                                 HiveAlliance alliance) {
        this.telemetry = telemetry;
        this.alliance = alliance;

        try {
            limelight = hardwareMap.get(Limelight3A.class, "limelight");
            limelight.pipelineSwitch(alliance == HiveAlliance.BLUE ? 0 : 1);
            limelight.start();
        } catch (RuntimeException exception) {
            // if something goes wrong, telemetry displays to driver alerting the error
            limelight = null;
            telemetry.addData("Limelight error", exception.getMessage());
        }
    }

    /**
     * Processes the newest camera result for one viewing side.
     *
     * @param requestedSide side the robot is physically positioned to inspect
     * @return a confirmed observation, or null when no trustworthy decision is ready yet
     */
    public HiveObservation observe(FieldSide requestedSide) {
        if (limelight == null) {
            telemetry.addLine("Limelight unavailable");
            // Resets Limelight frame counting
            resetConfirmation();
            return null;
        }

        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid()) {
            telemetry.addLine("No valid Limelight result");
            // Resets Limelight frame counting
            resetConfirmation();
            return null;
        }

        List<LLResultTypes.FiducialResult> tags = result.getFiducialResults();
        if (tags == null || tags.isEmpty()) {
            telemetry.addLine("No AprilTags in Limelight result");
            // Resets Limelight frame counting
            resetConfirmation();
            return null;
        }

        LLResultTypes.FiducialResult best = null;
        for (LLResultTypes.FiducialResult tag : tags) {
            FieldSide tagSide = sideForTag(alliance, tag.getFiducialId());
            if (tagSide != requestedSide
                    || tag.getTargetArea() < HiveCycleAutoConfig.MIN_TARGET_AREA) {
                continue;
            }
            if (best == null || tag.getTargetArea() > best.getTargetArea()) {
                best = tag;
            }
        }

        if (best == null) {
            telemetry.addData("Relevant tag", "none for %s %s", alliance, requestedSide);
            // Resets Limelight frame counting
            resetConfirmation();
            return null;
        }

        Pose3D targetPose = best.getTargetPoseCameraSpace();
        if (targetPose == null) {
            telemetry.addLine("Tag has no 3D pose; enable Full 3D in the Limelight pipeline");
            // Resets Limelight frame counting
            resetConfirmation();
            return null;
        }

        // AprilTag's rotation along the x-axis (facing forward = 0, larger number is 90+ degrees)
        double rawRoll = targetPose.getOrientation().getRoll(AngleUnit.DEGREES);
        double correctedRoll = wrapDegrees(rawRoll - HiveCycleAutoConfig.ROLL_OFFSET_DEGREES);
        // If correctedRoll is less than the scorable roll limit, then it is up_scorable
        // Else, it is down_notScorable
        HiveObservation.CellState state = Math.abs(correctedRoll)
                < HiveCycleAutoConfig.SCORABLE_ROLL_LIMIT_DEGREES
                ? HiveObservation.CellState.UP_SCORABLE
                : HiveObservation.CellState.DOWN_NOT_SCORABLE;

       // state is either up and scorable or down and not scorable
        HiveObservation observation = new HiveObservation(
                best.getFiducialId(), requestedSide, state, correctedRoll,
                best.getTargetXDegrees(), best.getTargetArea());

        telemetry.addData("Hive tag", observation.tagId);
        // observation.state options are UP_SCORABLE or DOWN_NOT_SCORABLE
        telemetry.addData("Hive cell", "%s %s", observation.cellSide, observation.state);
        telemetry.addData("Tag roll", "%.1f deg", observation.rollDegrees);
        telemetry.addData("Tag tx", "%.1f deg", observation.txDegrees);

        // Confirmation whether the state remains the same 3 times
        if (lastCandidateSide == requestedSide && lastCandidateState == state) {
            confirmationCount++;
        } else {
            lastCandidateSide = requestedSide;
            lastCandidateState = state;
            confirmationCount = 1;
        }

        int required = Math.max(1, HiveCycleAutoConfig.REQUIRED_CONFIRMATIONS);
        telemetry.addData("Vision confirmation", "%d/%d", confirmationCount, required);
        return confirmationCount >= required ? observation : null;
    }

    // Switches alliance filtering and the Limelight pipeline during Init.
    public void setAlliance(HiveAlliance alliance) {
        if (this.alliance == alliance) {
            return;
        }
        this.alliance = alliance;
        resetConfirmation();
        if (limelight != null) {
            limelight.pipelineSwitch(alliance == HiveAlliance.BLUE ? 0 : 1);
        }
    }

    /** Stops Limelight polling when autonomous ends. */
    public void stop() {
        if (limelight != null) {
            limelight.stop();
        }
    }

    /** Maps the official BIOBUZZ tag ranges to their alliance-specific CELL side. */
    static FieldSide sideForTag(HiveAlliance alliance, int tagId) {
        if (alliance == HiveAlliance.RED) {
            if (tagId >= 30 && tagId <= 33) return FieldSide.SCORING;
            if (tagId >= 34 && tagId <= 37) return FieldSide.AUDIENCE;
        } else {
            if (tagId >= 38 && tagId <= 41) return FieldSide.AUDIENCE;
            if (tagId >= 42 && tagId <= 45) return FieldSide.SCORING;
        }
        return null;
    }

    // Normalizes an angle into (-180, 180] degrees for the roll threshold.
    // Trying to keep degrees standard so they are accurate
    private static double wrapDegrees(double degrees) {
        while (degrees > 180) degrees -= 360;
        while (degrees <= -180) degrees += 360;
        return degrees;
    }

    // Clears the consecutive-frame counter after a missing or incompatible detection.
    private void resetConfirmation() {
        lastCandidateSide = null;
        lastCandidateState = null;
        confirmationCount = 0;
    }
}

package org.firstinspires.ftc.teamcode.biobuzz2627.purePursuitAutos.hive;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.acmerobotics.roadrunner.ParallelAction;
import com.acmerobotics.roadrunner.Pose2d;

import org.firstinspires.ftc.teamcode.biobuzz2627.mechCode.IntakePurePursuit;
import org.firstinspires.ftc.teamcode.biobuzz2627.mechCode.ShooterPurePursuit;
import org.firstinspires.ftc.teamcode.biobuzz2627.mechCode.TransferPurePursuit;
import org.firstinspires.ftc.teamcode.biobuzz2627.purePursuitAutos.PurePursuitAutoBase;
import org.firstinspires.ftc.teamcode.purepursuit.Route;

/**
 * Complete BIOBUZZ autonomous cycle.
 *
 * <p>During Init, Gamepad 1 selects the alliance and starting side:</p>
 * <ul>
 *     <li>X = blue alliance</li>
 *     <li>B = red alliance</li>
 *     <li>D-pad down = audience starting side</li>
 *     <li>D-pad up = far/scoring-table starting side</li>
 *     <li>D-pad left = left side of the alliance parking zone</li>
 *     <li>D-pad right = right side of the alliance parking zone</li>
 *     <li>Left bumper = switch viewing sides by going around the HIVE</li>
 *     <li>Right bumper = switch viewing sides through the HIVE corridor</li>
 * </ul>
 *
 * <p>After Play, the robot drives to a viewing position and asks the Limelight whether the
 * selected HIVE CELL is upright and scorable. A scorable result sends the robot to shoot. A
 * down CELL or a search timeout sends it to the opposite viewing side. After shooting, the
 * robot collects more balls and returns to the last successful viewing side. At 20 seconds it
 * interrupts the cycle and parks, leaving 10 seconds of the autonomous period.</p>
 *
 * <p>The generic autonomous loop, nonblocking action handling, Pinpoint checks, and automatic
 * cleanup are inherited from {@link PurePursuitAutoBase}. The game-specific behavior remains
 * here so this file is the main place to read and modify the routine.</p>
 */
@Autonomous(name = "Hive Cycle Auto", group = "BIOBUZZ")
public class HiveCycleAuto extends PurePursuitAutoBase<HiveCycleAuto.State> {

    /** Each named stage in the autonomous state machine. */
    protected enum State {
        WAIT_FOR_ALLIANCE_PARTNER,
        MOVE_TO_VIEW,
        SEARCH_HIVE,
        MOVE_TO_OTHER_VIEW,
        MOVE_TO_SHOOTER,
        SHOOT,
        MOVE_TO_PICKUP,
        COLLECT,
        RETURN_TO_VIEW,
        PARK,
        END
    }

    private LimelightHiveDetector hiveDetector;
    private ShooterPurePursuit shooter;
    private IntakePurePursuit intake;
    private TransferPurePursuit transfer;

    // Side from which the robot is currently viewing the HIVE.
    private FieldSide currentView;

    // Init selections; these defaults are used until the driver changes them.
    private HiveAlliance selectedAlliance = HiveAlliance.BLUE;
    private FieldSide selectedStartSide = FieldSide.AUDIENCE;

    // LEFT relative to the perspective of the driver in their Alliance zone
    private ParkingSide selectedParkingSide = ParkingSide.LEFT;
    private HiveSwitchPath selectedSwitchPath = HiveSwitchPath.AROUND;

    // Builds the route matching the current Init selections.
    @Override
    protected Route route() {
        return HiveCycleRoutes.create(
                selectedAlliance,
                selectedStartSide,
                selectedParkingSide,
                selectedSwitchPath);
    }

    // Begins with the configurable partner delay, which can be zero to skip waiting.
    @Override
    protected State initialState() {
        currentView = selectedStartSide;
        return State.WAIT_FOR_ALLIANCE_PARTNER;
    }

    /** Creates the reusable shooter, intake, transfer, and Limelight mechanism objects. */
    @Override
    protected void initMechanisms() {
        shooter = new ShooterPurePursuit(hardwareMap, telemetry);
        intake = new IntakePurePursuit(hardwareMap, telemetry);
        transfer = new TransferPurePursuit(hardwareMap, telemetry);
        hiveDetector = new LimelightHiveDetector(
                hardwareMap, telemetry, selectedAlliance);
    }

    /**
     * Reads alliance, starting-side, parking-endpoint, and HIVE-crossing choices during Init.
     *
     * <p>{@link PurePursuitAutoBase} notices when {@link #initSelectionKey()} changes and then
     * rebuilds both the route and Pinpoint start pose. Changing alliances also switches the
     * active Limelight pipeline.</p>
     */
    @Override
    protected void updateInitSelection() {
        HiveAlliance previousAlliance = selectedAlliance;

        // FTC/Xbox labels: X is blue and B is red.
        if (gamepad1.x) {
            selectedAlliance = HiveAlliance.BLUE;
        } else if (gamepad1.b) {
            selectedAlliance = HiveAlliance.RED;
        }

        // Down points toward the audience; up points toward the far/scoring-table side.
        if (gamepad1.dpad_down) {
            selectedStartSide = FieldSide.AUDIENCE;
        } else if (gamepad1.dpad_up) {
            selectedStartSide = FieldSide.SCORING;
        }

        // Left/right are from the selected alliance Driver Station looking onto the field.
        if (gamepad1.dpad_left) {
            selectedParkingSide = ParkingSide.LEFT;
        } else if (gamepad1.dpad_right) {
            selectedParkingSide = ParkingSide.RIGHT;
        }

        if (gamepad1.left_bumper) {
            selectedSwitchPath = HiveSwitchPath.AROUND;
        } else if (gamepad1.right_bumper) {
            selectedSwitchPath = HiveSwitchPath.THROUGH;
        }

        if (hiveDetector != null && previousAlliance != selectedAlliance) {
            hiveDetector.setAlliance(selectedAlliance);
        }
    }

    /**
     * Returns a value that changes for any route selection. The base class rebuilds the route
     * whenever the driver changes alliance, starting side, parking endpoint, or HIVE crossing.
     */
    @Override
    protected Object initSelectionKey() {
        return selectedAlliance.name()
                + ":" + selectedStartSide.name()
                + ":" + selectedParkingSide.name()
                + ":" + selectedSwitchPath.name();
    }

    /** Shows the current selections and controls on the Driver Station during Init. */
    @Override
    protected void addInitTelemetry() {
        telemetry.addLine("--- HIVE CYCLE SELECTION ---");
        telemetry.addData("Alliance", selectedAlliance);
        telemetry.addData("Starting side", selectedStartSide == FieldSide.AUDIENCE
                ? "AUDIENCE" : "FAR / SCORING");
        addInitViewingTelemetry();
        addParkingTelemetry();
        addSwitchPathTelemetry();
        telemetry.addData("Alliance-partner wait", "%.1f s",
                Math.max(0, HiveCycleAutoConfig.ALLIANCE_PARTNER_WAIT_MS) / 1000.0);
        telemetry.addLine("Gamepad 1: X = BLUE, B = RED");
        telemetry.addLine("Gamepad 1: D-pad DOWN = AUDIENCE");
        telemetry.addLine("Gamepad 1: D-pad UP = FAR / SCORING");
        telemetry.addLine("Gamepad 1: D-pad LEFT/RIGHT = PARK LEFT/RIGHT");
        telemetry.addLine("Gamepad 1: LEFT BUMPER = AROUND HIVE");
        telemetry.addLine("Gamepad 1: RIGHT BUMPER = THROUGH HIVE");
    }

    /**
     * Runs one nonblocking update of the active autonomous state.
     *
     * <p>This method is called repeatedly by the inherited OpMode loop. Drive paths and shooter
     * Actions therefore progress over many calls instead of blocking vision, telemetry, or the
     * 20-second parking check.</p>
     */
    @Override
    protected void mainStateMachine() {
        if (shouldStartParking()) {
            shooter.stop();
            intake.stop();
            transfer.stop();
            nextState(State.PARK);
            return;
        }

        telemetry.addData("Alliance", selectedAlliance);
        telemetry.addData("Viewing side", currentView);
        addCurrentViewingTelemetry();
        addSwitchPathTelemetry();
        addParkingTelemetry();
        telemetry.addData("Park countdown", "%.1f s",
                Math.max(0, HiveCycleAutoConfig.PARK_AT_MS - programElapsedMillis()) / 1000.0);

        switch (getState()) {
            case WAIT_FOR_ALLIANCE_PARTNER:
                waitForAlliancePartner();
                break;

            case MOVE_TO_VIEW:
                runRouteStepThen(viewStep(currentView), State.SEARCH_HIVE);
                break;

            case SEARCH_HIVE:
                searchHive();
                break;

            case MOVE_TO_OTHER_VIEW:
                if (stageFinished) {
                    currentView = currentView.opposite();
                }
                runRouteStepThen(
                        switchStep(currentView),
                        State.SEARCH_HIVE);
                break;

            case MOVE_TO_SHOOTER:
                runRouteStepThen(shooterStep(currentView), State.SHOOT);
                break;

            case SHOOT:
                runActionThen(
                        () -> new ParallelAction(
                                shooter.shootForMillis(HiveCycleAutoConfig.SHOOT_TIME_MS),
                                transfer.transferForMillis(
                                        HiveCycleAutoConfig.SHOOT_TIME_MS),
                                intake.intakeForMillis(HiveCycleAutoConfig.SHOOT_TIME_MS)),
                        State.MOVE_TO_PICKUP);
                break;

            case MOVE_TO_PICKUP:
                if (stageFinished) {
                    intake.startIntake();
                }
                runRouteStepThen(HiveCycleRoutes.PICKUP, State.COLLECT);
                break;

            case COLLECT:
                collectBalls();
                break;

            case RETURN_TO_VIEW:
                runRouteStepThen(viewStep(currentView), State.SEARCH_HIVE);
                break;

            case PARK:
                runRouteStepThen(HiveCycleRoutes.PARK, State.END);
                break;

            case END:
                drive.stop();
                shooter.stop();
                intake.stop();
                transfer.stop();
                break;
        }
    }

    /** Returns true once 20 seconds have elapsed and the robot is not already parking. */
    private boolean shouldStartParking() {
        return programElapsedMillis() >= HiveCycleAutoConfig.PARK_AT_MS
                && getState() != State.PARK
                && getState() != State.END;
    }

    /**
     * Holds the robot still after Play so an alliance partner can move first. The wait duration
     * is Dashboard-configurable, and zero advances immediately to the first viewing path.
     */
    private void waitForAlliancePartner() {
        if (stageFinished) {
            initializeStateVariables();
        }

        long waitMillis = Math.max(0, HiveCycleAutoConfig.ALLIANCE_PARTNER_WAIT_MS);
        long remainingMillis = Math.max(0, waitMillis - stateElapsedMillis());
        telemetry.addData("Waiting for alliance partner", "%.1f s remaining",
                remainingMillis / 1000.0);

        if (stateElapsedMillis() >= waitMillis) {
            nextState(State.MOVE_TO_VIEW);
        }
    }

    /**
     * Examines confirmed Limelight observations while the robot is stopped at a viewing point.
     * A scorable CELL advances to shooting; a down CELL or timeout tries the opposite side.
     */
    private void searchHive() {
        if (stageFinished) {
            initializeStateVariables();
        }

        HiveObservation observation = hiveDetector.observe(currentView);
        if (observation != null) {
            nextState(observation.isScorable()
                    ? State.MOVE_TO_SHOOTER : State.MOVE_TO_OTHER_VIEW);
            return;
        }

        if (isTimedOut(HiveCycleAutoConfig.SEARCH_TIMEOUT_MS)) {
            nextState(State.MOVE_TO_OTHER_VIEW);
        }
    }

    /** Keeps the intake running at the pickup point, then returns to the viewing cycle. */
    private void collectBalls() {
        if (stageFinished) {
            initializeStateVariables();
        }
        if (isTimedOut(HiveCycleAutoConfig.COLLECT_TIME_MS)) {
            intake.stop();
            nextState(State.RETURN_TO_VIEW);
        }
    }

    /** Converts a viewing side into the corresponding route-step index. */
    private static int viewStep(FieldSide side) {
        return side == FieldSide.AUDIENCE
                ? HiveCycleRoutes.AUDIENCE_VIEW : HiveCycleRoutes.SCORING_VIEW;
    }

    /** Converts a viewing side into the corresponding shooter-route-step index. */
    private static int shooterStep(FieldSide side) {
        return side == FieldSide.AUDIENCE
                ? HiveCycleRoutes.AUDIENCE_SHOOTER : HiveCycleRoutes.SCORING_SHOOTER;
    }

    /** Selects the prebuilt crossing path that ends at the requested new viewing side. */
    private static int switchStep(FieldSide destination) {
        return destination == FieldSide.AUDIENCE
                ? HiveCycleRoutes.SWITCH_TO_AUDIENCE
                : HiveCycleRoutes.SWITCH_TO_SCORING;
    }

    /**
     * Reports the selected colored zone, left/right endpoint, exact target pose, and live robot
     * position. This appears during Init and throughout autonomous for easy field verification.
     */
    private void addParkingTelemetry() {
        Pose2d target = HiveCycleRoutes.parkingPose(selectedAlliance, selectedParkingSide);
        telemetry.addData("Parking selection", "%s zone / %s",
                selectedAlliance, selectedParkingSide);
        telemetry.addData("Parking target", "X %.1f, Y %.1f, heading %.0f deg",
                target.position.x, target.position.y,
                Math.toDegrees(target.heading.toDouble()));

        if (drive != null) {
            Pose2d current = drive.getPose();
            telemetry.addData("Robot field position", "X %.1f, Y %.1f, heading %.0f deg",
                    current.position.x, current.position.y,
                    Math.toDegrees(current.heading.toDouble()));
        }
    }

    /** Reports the selected side-switch style and its alliance-mirrored clearance waypoint. */
    private void addSwitchPathTelemetry() {
        telemetry.addData("Side-switch path", selectedSwitchPath);
        if (selectedSwitchPath == HiveSwitchPath.AROUND) {
            telemetry.addData("Outer switch waypoint", "X %.1f",
                    HiveCycleRoutes.mirroredX(
                            selectedAlliance, HiveCycleAutoConfig.OUTER_SWITCH_X_ABS));
        } else {
            telemetry.addData("Inner switch waypoint", "X %.1f, Y %.1f",
                    HiveCycleRoutes.mirroredX(
                            selectedAlliance, HiveCycleAutoConfig.INNER_SWITCH_X_ABS),
                    HiveCycleAutoConfig.INNER_SWITCH_Y);
        }
    }

    /** Shows both final viewing coordinates during Init so they can be checked before Play. */
    private void addInitViewingTelemetry() {
        Pose2d start = HiveCycleRoutes.startingPose(selectedAlliance, selectedStartSide);
        Pose2d audience = HiveCycleRoutes.viewingPose(
                selectedAlliance, FieldSide.AUDIENCE);
        Pose2d scoring = HiveCycleRoutes.viewingPose(
                selectedAlliance, FieldSide.SCORING);
        Pose2d audienceShooter = HiveCycleRoutes.shooterPose(
                selectedAlliance, FieldSide.AUDIENCE);
        Pose2d scoringShooter = HiveCycleRoutes.shooterPose(
                selectedAlliance, FieldSide.SCORING);
        telemetry.addData("Selected start target", "X %.1f, Y %.1f",
                start.position.x, start.position.y);
        telemetry.addData("Audience view target", "X %.1f, Y %.1f",
                audience.position.x, audience.position.y);
        telemetry.addData("Far/scoring view target", "X %.1f, Y %.1f",
                scoring.position.x, scoring.position.y);
        telemetry.addData("Audience shooter target", "X %.1f, Y %.1f",
                audienceShooter.position.x, audienceShooter.position.y);
        telemetry.addData("Far/scoring shooter target", "X %.1f, Y %.1f",
                scoringShooter.position.x, scoringShooter.position.y);
        if (Math.abs(start.position.y) > 63
                || Math.abs(audience.position.y) > 63
                || Math.abs(scoring.position.y) > 63) {
            telemetry.addLine("WARNING: Y beyond +/-63 puts part of an 18-inch robot outside "
                    + "a +/-72-inch field.");
        }
    }

    /** Shows the one final viewing coordinate associated with the current viewing side. */
    private void addCurrentViewingTelemetry() {
        Pose2d target = HiveCycleRoutes.viewingPose(selectedAlliance, currentView);
        telemetry.addData("Current view target", "X %.1f, Y %.1f",
                target.position.x, target.position.y);
    }

    /** Stops every mechanism when autonomous ends or the Stop button is pressed. */
    @Override
    protected void stopMechanisms() {
        if (shooter != null) shooter.stop();
        if (intake != null) intake.stop();
        if (transfer != null) transfer.stop();
        if (hiveDetector != null) hiveDetector.stop();
    }
}

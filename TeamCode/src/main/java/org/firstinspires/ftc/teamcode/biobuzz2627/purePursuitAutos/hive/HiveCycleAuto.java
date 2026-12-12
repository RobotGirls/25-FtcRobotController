package org.firstinspires.ftc.teamcode.biobuzz2627.purePursuitAutos.hive;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.biobuzz2627.mechCode.IntakePurePursuit;
import org.firstinspires.ftc.teamcode.biobuzz2627.mechCode.ShooterPurePursuit;
import org.firstinspires.ftc.teamcode.biobuzz2627.purePursuitAutos.PurePursuitAutoBase;
import org.firstinspires.ftc.teamcode.purepursuit.Route;

/**
 * Complete BIOBUZZ autonomous cycle.
 *
 * <p>During Init, Gamepad 1 selects the alliance and starting side:</p>
 * <ul>
 *     <li>X = blue alliance</li>
 *     <li>B = red alliance</li>
 *     <li>D-pad down = audience side</li>
 *     <li>D-pad up = far/scoring-table side</li>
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

    /** Side from which the robot is currently viewing the HIVE. */
    private FieldSide currentView;

    /** Init selections; these defaults are used until the driver changes them. */
    private HiveAlliance selectedAlliance = HiveAlliance.BLUE;
    private FieldSide selectedStartSide = FieldSide.AUDIENCE;

    /** Builds the route matching the current Init selections. */
    @Override
    protected Route route() {
        return HiveCycleRoutes.create(selectedAlliance, selectedStartSide);
    }

    /** Begins by driving to the viewing position on the selected starting side. */
    @Override
    protected State initialState() {
        currentView = selectedStartSide;
        return State.MOVE_TO_VIEW;
    }

    /** Creates the reusable shooter, intake, and Limelight mechanism objects. */
    @Override
    protected void initMechanisms() {
        shooter = new ShooterPurePursuit(hardwareMap, telemetry);
        intake = new IntakePurePursuit(hardwareMap, telemetry);
        hiveDetector = new LimelightHiveDetector(
                hardwareMap, telemetry, selectedAlliance);
    }

    /**
     * Reads alliance and starting-side choices continuously during Init.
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

        if (hiveDetector != null && previousAlliance != selectedAlliance) {
            hiveDetector.setAlliance(selectedAlliance);
        }
    }

    /** Returns a simple value that changes whenever either Init selection changes. */
    @Override
    protected Object initSelectionKey() {
        return selectedAlliance.name() + ":" + selectedStartSide.name();
    }

    /** Shows the current selections and controls on the Driver Station during Init. */
    @Override
    protected void addInitTelemetry() {
        telemetry.addLine("--- HIVE CYCLE SELECTION ---");
        telemetry.addData("Alliance", selectedAlliance);
        telemetry.addData("Starting side", selectedStartSide == FieldSide.AUDIENCE
                ? "AUDIENCE" : "FAR / SCORING");
        telemetry.addLine("Gamepad 1: X = BLUE, B = RED");
        telemetry.addLine("Gamepad 1: D-pad DOWN = AUDIENCE");
        telemetry.addLine("Gamepad 1: D-pad UP = FAR / SCORING");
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
            nextState(State.PARK);
            return;
        }

        telemetry.addData("Alliance", selectedAlliance);
        telemetry.addData("Viewing side", currentView);
        telemetry.addData("Park countdown", "%.1f s",
                Math.max(0, HiveCycleAutoConfig.PARK_AT_MS - programElapsedMillis()) / 1000.0);

        switch (getState()) {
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
                runRouteStepThen(viewStep(currentView), State.SEARCH_HIVE);
                break;

            case MOVE_TO_SHOOTER:
                runRouteStepThen(shooterStep(currentView), State.SHOOT);
                break;

            case SHOOT:
                runActionThen(
                        () -> shooter.shootForMillis(HiveCycleAutoConfig.SHOOT_TIME_MS),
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

    /** Stops every mechanism when autonomous ends or the Stop button is pressed. */
    @Override
    protected void stopMechanisms() {
        if (shooter != null) shooter.stop();
        if (intake != null) intake.stop();
        if (hiveDetector != null) hiveDetector.stop();
    }
}

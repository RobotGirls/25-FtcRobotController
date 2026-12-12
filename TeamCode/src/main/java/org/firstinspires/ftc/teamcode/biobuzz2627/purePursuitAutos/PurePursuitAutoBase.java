package org.firstinspires.ftc.teamcode.biobuzz2627.purePursuitAutos;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.Pose2d;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.biobuzz2627.PurePursuit.PurePursuitDrive;
import org.firstinspires.ftc.teamcode.purepursuit.Route;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * State-machine base for pure pursuit autonomous OpModes.
 *
 * <p>The child OpMode owns a typed enum and advances it with {@link #nextState(Enum)}. Each
 * state's Action is ticked once per OpMode loop instead of blocking the whole autonomous. Route
 * definitions still live in the PurePursuit module so the FieldViewer can simulate the same
 * paths.</p>
 */
public abstract class PurePursuitAutoBase<S extends Enum<S>> extends LinearOpMode {
    protected PurePursuitDrive drive;

    /** True until the current state's entry block has initialized its variables and Action. */
    protected boolean stageFinished = true;
    protected long stateStartTime;
    protected long programStartTime;

    private Route activeRoute;
    private Map<String, Action> markerActions = Collections.emptyMap();
    private Action stateAction;
    private S programState;

    protected abstract Route route();

    /** First state entered when the driver presses Play. */
    protected abstract S initialState();

    /** Called once per OpMode loop. Implement this as a switch over {@link #getState()}. */
    protected abstract void mainStateMachine();

    /** Mechanism Actions to run at the route's marker steps, by marker name. */
    protected Map<String, Action> markers() {
        return Collections.emptyMap();
    }

    /** Set up mechanism hardware (called during init). */
    protected void initMechanisms() {}

    /** Turn mechanisms off; always called when the OpMode ends, even if stopped early. */
    protected void stopMechanisms() {}

    /** Read gamepad choices that are allowed to change the route during Init. */
    protected void updateInitSelection() {}

    /**
     * Stable value representing the current Init selection. When it changes, the route and
     * drive are rebuilt with the newly selected start pose. Fixed-route autos can leave this null.
     */
    protected Object initSelectionKey() {
        return null;
    }

    /** Additional telemetry shown during Init, after the shared route/localizer information. */
    protected void addInitTelemetry() {}

    protected final S getState() {
        return programState;
    }

    protected final Route getRoute() {
        return activeRoute;
    }

    protected final long stateElapsedMillis() {
        return nowMillis() - stateStartTime;
    }

    protected final long programElapsedMillis() {
        return nowMillis() - programStartTime;
    }

    /** Matches Gluten Free's state entry pattern for direct mechanism-control states. */
    protected final void initializeStateVariables() {
        if (!stageFinished) {
            throw new IllegalStateException("State " + programState + " is already initialized");
        }
        stageFinished = false;
        stateStartTime = nowMillis();
        stateAction = null;
    }

    /** State entry for a route step or other nonblocking Action. */
    protected final void initializeStateVariables(Action action) {
        initializeStateVariables();
        stateAction = action;
    }

    /** Runs the current state's Action once. Returns true on the loop where it finishes. */
    protected final boolean updateStateAction() {
        if (stateAction == null) {
            throw new IllegalStateException("State " + programState + " has no Action");
        }

        TelemetryPacket packet = new TelemetryPacket();
        packet.put("state", programState.name());
        packet.put("state time (ms)", stateElapsedMillis());
        packet.put("program time (ms)", programElapsedMillis());
        stateAction.preview(packet.fieldOverlay());
        boolean running = stateAction.run(packet);
        FtcDashboard.getInstance().sendTelemetryPacket(packet);
        if (!running) {
            stateAction = null;
        }
        return !running;
    }

    /** Initializes and runs one shared route step, then advances when that step is complete. */
    protected final void runRouteStepThen(int stepIndex, S next) {
        if (stopForDriveFault()) {
            return;
        }
        if (stageFinished) {
            if (stepIndex < 0 || stepIndex >= activeRoute.steps.size()) {
                throw new IllegalArgumentException("Route step index out of range: " + stepIndex);
            }
            initializeStateVariables(drive.runStep(activeRoute.steps.get(stepIndex), markerActions));
        }
        if (updateStateAction()) {
            finishActionOrStop(next);
        }
    }

    /** Initializes and runs any custom Action, then advances when that Action is complete. */
    protected final void runActionThen(Supplier<Action> actionFactory, S next) {
        if (stopForDriveFault()) {
            return;
        }
        if (stageFinished) {
            initializeStateVariables(actionFactory.get());
        }
        if (updateStateAction()) {
            finishActionOrStop(next);
        }
    }

    /** A localization or follower fault is fatal: stop instead of entering the next state. */
    private void finishActionOrStop(S next) {
        if (!drive.hasFault()) {
            nextState(next);
            return;
        }

        stopForDriveFault();
    }

    /** Safe to call repeatedly while the SDK finishes processing an OpMode stop request. */
    private boolean stopForDriveFault() {
        if (!drive.hasFault()) {
            return false;
        }
        drive.stop();
        Pose2d stopped = drive.getPose();
        telemetry.addData("AUTONOMOUS STOPPED", drive.getFault());
        telemetry.addData("STOP X", "%.2f in", stopped.position.x);
        telemetry.addData("STOP Y", "%.2f in", stopped.position.y);
        telemetry.addData("STOP HEADING", "%.1f deg",
                Math.toDegrees(stopped.heading.toDouble()));
        telemetry.addData("STOP PARALLEL TICKS", drive.getParallelEncoderTicks());
        telemetry.addData("STOP PERPENDICULAR TICKS", drive.getPerpendicularEncoderTicks());
        telemetry.update();
        requestOpModeStop();
        return true;
    }

    /** Change states. The new state's entry block runs on the next OpMode loop. */
    protected final void nextState(S next) {
        drive.stop();
        stateAction = null;
        programState = next;
        stateStartTime = nowMillis();
        stageFinished = true;
    }

    /** Stops the drivetrain and the OpMode instead of continuing after a localization/path fault. */
    protected final void abortAutonomous(String reason) {
        drive.stop();
        stateAction = null;
        telemetry.addLine("AUTO ABORTED");
        telemetry.addLine(reason);
        telemetry.addData("Last pose", drive.getPose());
        telemetry.update();
        requestOpModeStop();
    }

    /** State-relative timeout helper, disabled while the OpMode is in init. */
    protected final boolean isTimedOut(long milliseconds) {
        return isStarted() && stateElapsedMillis() > milliseconds;
    }

    @Override
    public final void runOpMode() {
        activeRoute = route();
        drive = PurePursuitDrive.create(hardwareMap, activeRoute.startPose);
        drive.setRouteName(activeRoute.name);
        initMechanisms();
        try {
            markerActions = markers();
            Object selectionKey = initSelectionKey();

            while (opModeInInit()) {
                updateInitSelection();
                Object updatedSelectionKey = initSelectionKey();
                if (!Objects.equals(selectionKey, updatedSelectionKey)) {
                    drive.stop();
                    activeRoute = route();
                    drive = PurePursuitDrive.create(hardwareMap, activeRoute.startPose);
                    drive.setRouteName(activeRoute.name);
                    markerActions = markers();
                    selectionKey = updatedSelectionKey;
                }
                drive.updatePoseEstimate();
                drive.reportIdle("waiting for start");
                telemetry.addData("Route", activeRoute.name);
                telemetry.addLine(activeRoute.description);
                if (activeRoute.requiresHolonomic && !drive.holonomic) {
                    telemetry.addLine("WARNING: this route strafes and needs a mecanum drive");
                }
                telemetry.addData("Start pose", activeRoute.startPose);
                telemetry.addData("Localizer pose", drive.getPose());
                telemetry.addData("Pinpoint", drive.getLocalizationStatus());
                telemetry.addData("Pinpoint parallel ticks", drive.getParallelEncoderTicks());
                telemetry.addData("Pinpoint perpendicular ticks",
                        drive.getPerpendicularEncoderTicks());
                if (!drive.isLocalizationReady()) {
                    telemetry.addLine("STOP: Pinpoint must say READY before this auto can drive");
                }
                addInitTelemetry();
                telemetry.update();
            }
            if (isStopRequested()) {
                return;
            }

            programStartTime = nowMillis();
            stateStartTime = programStartTime;
            programState = initialState();
            stageFinished = true;

            while (opModeIsActive()) {
                mainStateMachine();
                if (drive.hasFault()) {
                    break;
                }
                telemetry.addData("State", programState);
                telemetry.addData("State time (ms)", stateElapsedMillis());
                telemetry.addData("Program time (ms)", programElapsedMillis());
                telemetry.addData("Pinpoint", drive.getLocalizationStatus());
                if (drive.hasFault()) {
                    telemetry.addData("AUTONOMOUS STOPPED", drive.getFault());
                }
                telemetry.update();

                if (stageFinished) {
                    drive.updatePoseEstimate();
                    drive.reportIdle("state: " + programState.name().toLowerCase());
                }
                idle();
            }
        } finally {
            drive.stop();
            stopMechanisms();
        }
    }

    private static long nowMillis() {
        return System.nanoTime() / 1_000_000L;
    }
}

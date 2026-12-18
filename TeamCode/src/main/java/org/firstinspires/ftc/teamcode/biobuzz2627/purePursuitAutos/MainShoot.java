package org.firstinspires.ftc.teamcode.biobuzz2627.purePursuitAutos;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.ParallelAction;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.biobuzz2627.mechCode.IntakePurePursuit;
import org.firstinspires.ftc.teamcode.biobuzz2627.mechCode.ShooterPurePursuit;
import org.firstinspires.ftc.teamcode.biobuzz2627.mechCode.TransferPurePursuit;
import org.firstinspires.ftc.teamcode.purepursuit.Route;
import org.firstinspires.ftc.teamcode.purepursuit.paths.BioBuzzRoutes;

import java.util.HashMap;
import java.util.Map;


/** Moves forward, shoots, clears the Hive by strafing, and parks. */
@Autonomous(name = "Main Shoot", group = "Pure Pursuit")
public class MainShoot extends PurePursuitAutoBase<MainShoot.State> {
    private static final long SHOOT_TIME_MS = 4000;

    enum State {
        MOVE_FORWARD,
        SHOOT,
        STRAFE_CLEAR_OF_HIVE,
        DRIVE_TO_PARK,
        STRAFE_INTO_PARK,
        END
    }

    IntakePurePursuit intake;
    ShooterPurePursuit shooter;
    TransferPurePursuit transfer;

    @Override
    protected Route route() {
        return BioBuzzRoutes.MAIN_SHOOT;
    }

    @Override
    protected State initialState() {
        return State.MOVE_FORWARD;
    }

    /** Runs all three ball-handling mechanisms together at the shooting marker. */
    @Override
    protected Map<String, Action> markers() {
        Map<String, Action> map = new HashMap<>();
        map.put(BioBuzzRoutes.SHOOT, new ParallelAction(
                shooter.shootForMillis(SHOOT_TIME_MS),
                transfer.transferForMillis(SHOOT_TIME_MS),
                intake.intakeArtifact()));
        return map;
    }

    @Override
    protected void mainStateMachine() {
        switch (getState()) {
            case MOVE_FORWARD:
                runRouteStepThen(0, State.SHOOT);
                break;
            case SHOOT:
                runRouteStepThen(1, State.STRAFE_CLEAR_OF_HIVE);
                break;
            case STRAFE_CLEAR_OF_HIVE:
                runRouteStepThen(2, State.DRIVE_TO_PARK);
                break;
            case DRIVE_TO_PARK:
                runRouteStepThen(3, State.STRAFE_INTO_PARK);
                break;
            case STRAFE_INTO_PARK:
                runRouteStepThen(4, State.END);
                break;
            case END:
                drive.stop();
                break;
        }
    }

    // 3. Initialize your mechanism
    @Override
    protected void initMechanisms() {
        intake = new IntakePurePursuit(hardwareMap, telemetry);
        shooter = new ShooterPurePursuit(hardwareMap, telemetry);
        transfer = new TransferPurePursuit(hardwareMap, telemetry);

    }

    @Override
    protected void stopMechanisms() {
        shooter.stop();
        intake.stop();
        transfer.stop();
    }
}

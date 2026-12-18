package org.firstinspires.ftc.teamcode.biobuzz2627.purePursuitAutos;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.purepursuit.Route;
import org.firstinspires.ftc.teamcode.purepursuit.paths.BioBuzzRoutes;

/**
 * Drive-only copy of Main Shoot. It follows the same Pure Pursuit route but intentionally does
 * not initialize or command the shooter, intake, feeder, servos, or any other mechanism.
 */
@Autonomous(name = "Main Shoot - Drive", group = "Pure Pursuit")
public class MainShootDriveOnly extends PurePursuitAutoBase<MainShootDriveOnly.State> {

    public enum State {
        MOVE_FORWARD,
        WAIT_AT_HIVE,
        STRAFE_CLEAR_OF_HIVE,
        DRIVE_TO_PARK,
        STRAFE_INTO_PARK,
        END
    }

    @Override
    protected Route route() {
        return BioBuzzRoutes.MAIN_SHOOT;
    }

    @Override
    protected State initialState() {
        return State.MOVE_FORWARD;
    }

    @Override
    protected void mainStateMachine() {
        switch (getState()) {
            case MOVE_FORWARD:
                runRouteStepThen(0, State.WAIT_AT_HIVE);
                break;
            case WAIT_AT_HIVE:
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
}

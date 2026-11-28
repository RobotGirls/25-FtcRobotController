package org.firstinspires.ftc.teamcode.biobuzz2627.purePursuitAutos;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.purepursuit.Route;
import org.firstinspires.ftc.teamcode.purepursuit.paths.BioBuzzRoutes;

/**
 * Drive-only copy of Garden Shoot. It follows the same Pure Pursuit route (including marker wait
 * times) but intentionally does not initialize or command any mechanism motors.
 */
@Autonomous(name = "Garden Shoot - Drive", group = "Pure Pursuit")
public class GardenShootDriveOnly extends PurePursuitAutoBase<GardenShootDriveOnly.State> {

    public enum State {
        DRIVE_TO_HIVE_1,
        WAIT_AT_HIVE_1,
        DRIVE_TO_GARDEN,
        WAIT_AT_GARDEN,
        DRIVE_TO_HIVE_2,
        WAIT_AT_HIVE_2,
        PARK,
        END
    }

    @Override
    protected Route route() {
        return BioBuzzRoutes.GARDEN_SHOOT;
    }

    @Override
    protected State initialState() {
        return State.DRIVE_TO_HIVE_1;
    }

    @Override
    protected void mainStateMachine() {
        switch (getState()) {
            case DRIVE_TO_HIVE_1:
                runRouteStepThen(0, State.WAIT_AT_HIVE_1);
                break;
            case WAIT_AT_HIVE_1:
                runRouteStepThen(1, State.DRIVE_TO_GARDEN);
                break;
            case DRIVE_TO_GARDEN:
                runRouteStepThen(2, State.WAIT_AT_GARDEN);
                break;
            case WAIT_AT_GARDEN:
                runRouteStepThen(3, State.DRIVE_TO_HIVE_2);
                break;
            case DRIVE_TO_HIVE_2:
                runRouteStepThen(4, State.WAIT_AT_HIVE_2);
                break;
            case WAIT_AT_HIVE_2:
                runRouteStepThen(5, State.PARK);
                break;
            case PARK:
                runRouteStepThen(6, State.END);
                break;
            case END:
                drive.stop();
                break;
        }
    }
}

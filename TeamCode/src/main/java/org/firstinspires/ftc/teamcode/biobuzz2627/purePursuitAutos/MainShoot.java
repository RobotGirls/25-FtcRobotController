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


/** Pure pursuit version of biobuzzautos/blueGardenAuto. */
@Autonomous(name = "Main Shoot", group = "Pure Pursuit")
public class MainShoot extends PurePursuitAutoBase<MainShoot.State> {
    private static final long SHOOT_TIME_MS = 4000;

    enum State {
        DRIVE_ACROSS_FIELD,
        SHOOT,
        DRIVE_BACK_INTO_ZONE,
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
        return State.DRIVE_ACROSS_FIELD;
    }

    /** Runs the transfer and shooter together at the route's shooting marker. */
    @Override
    protected Map<String, Action> markers() {
        Map<String, Action> map = new HashMap<>();
        map.put(BioBuzzRoutes.SHOOT, new ParallelAction(
                shooter.shootForMillis(SHOOT_TIME_MS),
                transfer.transferForMillis(SHOOT_TIME_MS)));
        return map;
    }

    @Override
    protected void mainStateMachine() {
        switch (getState()) {
            case DRIVE_ACROSS_FIELD:
                runRouteStepThen(0, State.SHOOT);
                break;
            case SHOOT:
                runRouteStepThen(1, State.DRIVE_BACK_INTO_ZONE);
                break;
            case DRIVE_BACK_INTO_ZONE:
                runRouteStepThen(2, State.END);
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

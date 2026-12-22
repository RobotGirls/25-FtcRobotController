package org.firstinspires.ftc.teamcode.biobuzz2627.isolatedPurePursuit;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;

/** Separate isolated drive-path copy; the original MainShoot OpMode remains unchanged. */
@Autonomous(name = "Isolated PP - Main Shoot Path", group = "Isolated Pure Pursuit")
public final class IsolatedMainShoot extends IsolatedPurePursuitAutoBase {
    @Override
    protected IsolatedRoute route() {
        return IsolatedBioBuzzRoutes.MAIN_SHOOT;
    }
}

package org.firstinspires.ftc.teamcode.biobuzz2627.isolatedPurePursuit;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;

/** Separate isolated copy; the original FlowerPark OpMode remains unchanged. */
@Autonomous(name = "Isolated PP - Flower Park", group = "Isolated Pure Pursuit")
public final class IsolatedFlowerPark extends IsolatedPurePursuitAutoBase {
    @Override
    protected IsolatedRoute route() {
        return IsolatedBioBuzzRoutes.FLOWER_PARK;
    }
}

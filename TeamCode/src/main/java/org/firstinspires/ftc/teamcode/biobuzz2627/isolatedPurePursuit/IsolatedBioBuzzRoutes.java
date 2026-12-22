package org.firstinspires.ftc.teamcode.biobuzz2627.isolatedPurePursuit;

/** Separate copies of the active BioBuzz routes, using only isolated path types. */
public final class IsolatedBioBuzzRoutes {
    private IsolatedBioBuzzRoutes() {}

    public static final IsolatedRoute FLOWER_PARK = IsolatedRoute.builder(
                    "Isolated BLUE Flower Park",
                    new IsolatedPose(-12, 69, Math.toRadians(-90)))
            .follow(IsolatedPath.builder("flower park")
                    .lookahead(6)
                    .to(-12, 60)
                    .power(0.5)
                    .to(34, 60)
                    .fixedHeading(Math.toRadians(-90))
                    .timeout(8)
                    .build())
            .build();

    public static final IsolatedRoute MAIN_SHOOT = IsolatedRoute.builder(
                    "Isolated BLUE Main Shoot",
                    new IsolatedPose(-66, 12, 0))
            .follow(IsolatedPath.builder("across field")
                    .to(-36, 12)
                    .to(-36, 40)
                    .to(0, 40)
                    .to(34, 40)
                    .timeout(12)
                    .build())
            .follow(IsolatedPath.builder("into parking zone")
                    .power(0.5)
                    .to(34, 60)
                    .timeout(5)
                    .build())
            .build();
}

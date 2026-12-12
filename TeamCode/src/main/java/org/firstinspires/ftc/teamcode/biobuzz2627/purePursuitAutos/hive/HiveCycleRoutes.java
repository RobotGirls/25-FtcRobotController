package org.firstinspires.ftc.teamcode.biobuzz2627.purePursuitAutos.hive;

import com.acmerobotics.roadrunner.Pose2d;

import org.firstinspires.ftc.teamcode.purepursuit.PurePursuitPath;
import org.firstinspires.ftc.teamcode.purepursuit.Route;

/**
 * Builds the six destination paths used by {@link HiveCycleAuto}.
 *
 * <p>Each path begins at the robot's live Pinpoint position, so the same destination can be
 * entered from different states. Red and blue share the same tuning values and are mirrored
 * across field X.</p>
 */
public final class HiveCycleRoutes {
    /** Route-step indices used by the state machine. Keep these aligned with create() order. */
    public static final int AUDIENCE_VIEW = 0;
    public static final int SCORING_VIEW = 1;
    public static final int AUDIENCE_SHOOTER = 2;
    public static final int SCORING_SHOOTER = 3;
    public static final int PICKUP = 4;
    public static final int PARK = 5;

    /** Static route factory; do not instantiate. */
    private HiveCycleRoutes() {}

    /**
     * Creates a route containing both viewing points, both shooting points, pickup, and park.
     *
     * @param alliance alliance whose half of the field the robot occupies
     * @param startSide audience or far/scoring starting side
     * @return complete route with a start pose matching the Init selections
     */
    public static Route create(HiveAlliance alliance, FieldSide startSide) {
        double xSign = alliance == HiveAlliance.RED ? 1 : -1;
        double heading = alliance == HiveAlliance.RED ? Math.PI : 0;
        double startY = yForSide(startSide,
                HiveCycleAutoConfig.AUDIENCE_START_Y,
                HiveCycleAutoConfig.SCORING_START_Y);

        return Route.builder(
                        String.format("Hive Cycle %s %s", alliance, startSide),
                        alliance == HiveAlliance.RED ? Route.Alliance.RED : Route.Alliance.BLUE,
                        new Pose2d(xSign * HiveCycleAutoConfig.START_X_ABS, startY, heading))
                .description("Find a scorable HIVE CELL, shoot, collect, repeat, then park.")
                .follow(path("audience viewing position",
                        xSign * HiveCycleAutoConfig.VIEW_X_ABS,
                        HiveCycleAutoConfig.AUDIENCE_VIEW_Y, heading))
                .follow(path("scoring viewing position",
                        xSign * HiveCycleAutoConfig.VIEW_X_ABS,
                        HiveCycleAutoConfig.SCORING_VIEW_Y, heading))
                .follow(path("audience shooter position",
                        xSign * HiveCycleAutoConfig.SHOOT_X_ABS,
                        HiveCycleAutoConfig.AUDIENCE_SHOOT_Y, heading))
                .follow(path("scoring shooter position",
                        xSign * HiveCycleAutoConfig.SHOOT_X_ABS,
                        HiveCycleAutoConfig.SCORING_SHOOT_Y, heading))
                .follow(path("pickup position",
                        xSign * HiveCycleAutoConfig.PICKUP_X_ABS,
                        yForSide(startSide,
                                HiveCycleAutoConfig.AUDIENCE_PICKUP_Y,
                                HiveCycleAutoConfig.SCORING_PICKUP_Y), heading))
                .follow(path("park",
                        xSign * HiveCycleAutoConfig.PARK_X_ABS,
                        yForSide(startSide,
                                HiveCycleAutoConfig.AUDIENCE_PARK_Y,
                                HiveCycleAutoConfig.SCORING_PARK_Y), heading))
                .build();
    }

    /** Creates one consistently tuned path to a destination. */
    private static PurePursuitPath path(String name, double x, double y, double heading) {
        return PurePursuitPath.builder()
                .name(name)
                .moveSpeed(HiveCycleAutoConfig.MOVE_SPEED)
                .followDistance(HiveCycleAutoConfig.FOLLOW_DISTANCE)
                .positionTolerance(HiveCycleAutoConfig.POSITION_TOLERANCE)
                .fixedHeading(heading)
                .timeout(HiveCycleAutoConfig.PATH_TIMEOUT_SECONDS)
                .to(x, y)
                .build();
    }

    /** Selects an audience-side or scoring-side Y coordinate. */
    private static double yForSide(FieldSide side, double audience, double scoring) {
        return side == FieldSide.AUDIENCE ? audience : scoring;
    }
}

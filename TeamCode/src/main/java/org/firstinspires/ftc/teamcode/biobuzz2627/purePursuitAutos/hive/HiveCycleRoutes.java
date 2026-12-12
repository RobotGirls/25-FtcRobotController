package org.firstinspires.ftc.teamcode.biobuzz2627.purePursuitAutos.hive;

import com.acmerobotics.roadrunner.Pose2d;

import org.firstinspires.ftc.teamcode.purepursuit.PurePursuitPath;
import org.firstinspires.ftc.teamcode.purepursuit.Route;

/**
 * Builds the destination and HIVE-switch paths used by {@link HiveCycleAuto}.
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
    public static final int PARK_LEFT = 5;
    public static final int PARK_RIGHT = 6;
    public static final int AROUND_TO_AUDIENCE = 7;
    public static final int AROUND_TO_SCORING = 8;
    public static final int THROUGH_TO_AUDIENCE = 9;
    public static final int THROUGH_TO_SCORING = 10;

    /** Static route factory; do not instantiate. */
    private HiveCycleRoutes() {}

    /**
     * Creates a route containing both viewing points, both shooting points, pickup, and both
     * parking endpoints in the selected alliance's colored zone.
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
        Pose2d leftPark = parkingPose(alliance, ParkingSide.LEFT);
        Pose2d rightPark = parkingPose(alliance, ParkingSide.RIGHT);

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
                .follow(path("park left",
                        leftPark.position.x, leftPark.position.y, heading))
                .follow(path("park right",
                        rightPark.position.x, rightPark.position.y, heading))
                .follow(aroundHivePath("around hive to audience",
                        xSign, FieldSide.SCORING, FieldSide.AUDIENCE, heading))
                .follow(aroundHivePath("around hive to scoring",
                        xSign, FieldSide.AUDIENCE, FieldSide.SCORING, heading))
                .follow(throughHivePath("through hive to audience",
                        xSign, FieldSide.AUDIENCE, heading))
                .follow(throughHivePath("through hive to scoring",
                        xSign, FieldSide.SCORING, heading))
                .build();
    }

    /**
     * Returns the configured target pose for one endpoint in the selected alliance's parking
     * zone. The autonomous also uses this method for Driver Station telemetry.
     */
    public static Pose2d parkingPose(HiveAlliance alliance, ParkingSide side) {
        double heading = alliance == HiveAlliance.RED ? Math.PI : 0;
        return new Pose2d(parkX(alliance, side), parkY(alliance, side), heading);
    }

    /** Creates one consistently tuned path to a destination. */
    private static PurePursuitPath path(String name, double x, double y, double heading) {
        return configuredPath(name, heading)
                .to(x, y)
                .build();
    }

    /**
     * Builds a three-leg clearance route: move outward, cross beside the HIVE, then return to
     * the destination viewing X. Source and destination Y values make each direction explicit.
     */
    private static PurePursuitPath aroundHivePath(String name, double xSign,
                                                  FieldSide source, FieldSide destination,
                                                  double heading) {
        double outsideX = xSign * HiveCycleAutoConfig.AROUND_HIVE_X_ABS;
        double sourceY = viewY(source);
        double destinationY = viewY(destination);
        return configuredPath(name, heading)
                .to(outsideX, sourceY)
                .to(outsideX, destinationY)
                .to(xSign * HiveCycleAutoConfig.VIEW_X_ABS, destinationY)
                .build();
    }

    /** Builds a route through the configured HIVE corridor and into the destination view. */
    private static PurePursuitPath throughHivePath(String name, double xSign,
                                                   FieldSide destination, double heading) {
        return configuredPath(name, heading)
                .to(xSign * HiveCycleAutoConfig.THROUGH_HIVE_X_ABS,
                        HiveCycleAutoConfig.THROUGH_HIVE_Y)
                .to(xSign * HiveCycleAutoConfig.VIEW_X_ABS, viewY(destination))
                .build();
    }

    /** Applies the shared speed, lookahead, tolerance, heading, and timeout settings. */
    private static PurePursuitPath.Builder configuredPath(String name, double heading) {
        return PurePursuitPath.builder()
                .name(name)
                .moveSpeed(HiveCycleAutoConfig.MOVE_SPEED)
                .followDistance(HiveCycleAutoConfig.FOLLOW_DISTANCE)
                .positionTolerance(HiveCycleAutoConfig.POSITION_TOLERANCE)
                .fixedHeading(heading)
                .timeout(HiveCycleAutoConfig.PATH_TIMEOUT_SECONDS);
    }

    /** Selects an audience-side or scoring-side Y coordinate. */
    private static double yForSide(FieldSide side, double audience, double scoring) {
        return side == FieldSide.AUDIENCE ? audience : scoring;
    }

    /** Returns the configured Y coordinate for a HIVE viewing side. */
    private static double viewY(FieldSide side) {
        return yForSide(side,
                HiveCycleAutoConfig.AUDIENCE_VIEW_Y,
                HiveCycleAutoConfig.SCORING_VIEW_Y);
    }

    /** Selects the explicitly tuned red/blue, left/right parking X coordinate. */
    private static double parkX(HiveAlliance alliance, ParkingSide side) {
        if (alliance == HiveAlliance.RED) {
            return side == ParkingSide.LEFT
                    ? HiveCycleAutoConfig.RED_PARK_LEFT_X
                    : HiveCycleAutoConfig.RED_PARK_RIGHT_X;
        }
        return side == ParkingSide.LEFT
                ? HiveCycleAutoConfig.BLUE_PARK_LEFT_X
                : HiveCycleAutoConfig.BLUE_PARK_RIGHT_X;
    }

    /** Selects the explicitly tuned red/blue, left/right parking Y coordinate. */
    private static double parkY(HiveAlliance alliance, ParkingSide side) {
        if (alliance == HiveAlliance.RED) {
            return side == ParkingSide.LEFT
                    ? HiveCycleAutoConfig.RED_PARK_LEFT_Y
                    : HiveCycleAutoConfig.RED_PARK_RIGHT_Y;
        }
        return side == ParkingSide.LEFT
                ? HiveCycleAutoConfig.BLUE_PARK_LEFT_Y
                : HiveCycleAutoConfig.BLUE_PARK_RIGHT_Y;
    }
}

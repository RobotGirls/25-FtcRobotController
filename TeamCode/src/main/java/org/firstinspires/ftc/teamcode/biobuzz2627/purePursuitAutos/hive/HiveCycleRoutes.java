package org.firstinspires.ftc.teamcode.biobuzz2627.purePursuitAutos.hive;

import com.acmerobotics.roadrunner.Pose2d;

import org.firstinspires.ftc.teamcode.purepursuit.PurePursuitPath;
import org.firstinspires.ftc.teamcode.purepursuit.Route;

/**
 * Builds the destination and HIVE-switch paths used by {@link HiveCycleAuto}.
 *
 * <p>Each path begins at the robot's live Pinpoint position, so the same destination can be
 * entered from different states. Viewing and parking targets are explicit per alliance. Start,
 * shooter, pickup, and inner/outer switch X coordinates are mirrored through field X by
 * {@link #mirroredX(HiveAlliance, double)}.</p>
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
        double heading = alliance == HiveAlliance.RED ? Math.PI : 0;
        double startY = yForSide(startSide,
                HiveCycleAutoConfig.AUDIENCE_START_Y,
                HiveCycleAutoConfig.SCORING_START_Y);
        Pose2d audienceView = viewingPose(alliance, FieldSide.AUDIENCE);
        Pose2d scoringView = viewingPose(alliance, FieldSide.SCORING);
        Pose2d leftPark = parkingPose(alliance, ParkingSide.LEFT);
        Pose2d rightPark = parkingPose(alliance, ParkingSide.RIGHT);

        return Route.builder(
                        String.format("Hive Cycle %s %s", alliance, startSide),
                        alliance == HiveAlliance.RED ? Route.Alliance.RED : Route.Alliance.BLUE,
                        new Pose2d(mirroredX(alliance, HiveCycleAutoConfig.START_X_ABS),
                                startY, heading))
                .description("Find a scorable HIVE CELL, shoot, collect, repeat, then park.")
                .follow(path("audience viewing position",
                        audienceView.position.x, audienceView.position.y, heading))
                .follow(path("scoring viewing position",
                        scoringView.position.x, scoringView.position.y, heading))
                .follow(path("audience shooter position",
                        mirroredX(alliance, HiveCycleAutoConfig.SHOOT_X_ABS),
                        HiveCycleAutoConfig.AUDIENCE_SHOOT_Y, heading))
                .follow(path("scoring shooter position",
                        mirroredX(alliance, HiveCycleAutoConfig.SHOOT_X_ABS),
                        HiveCycleAutoConfig.SCORING_SHOOT_Y, heading))
                .follow(path("pickup position",
                        mirroredX(alliance, HiveCycleAutoConfig.PICKUP_X_ABS),
                        yForSide(startSide,
                                HiveCycleAutoConfig.AUDIENCE_PICKUP_Y,
                                HiveCycleAutoConfig.SCORING_PICKUP_Y), heading))
                .follow(path("park left",
                        leftPark.position.x, leftPark.position.y, heading))
                .follow(path("park right",
                        rightPark.position.x, rightPark.position.y, heading))
                .follow(aroundHivePath("around hive to audience",
                        alliance, FieldSide.SCORING, FieldSide.AUDIENCE, heading))
                .follow(aroundHivePath("around hive to scoring",
                        alliance, FieldSide.AUDIENCE, FieldSide.SCORING, heading))
                .follow(throughHivePath("through hive to audience",
                        alliance, FieldSide.AUDIENCE, heading))
                .follow(throughHivePath("through hive to scoring",
                        alliance, FieldSide.SCORING, heading))
                .build();
    }

    /** Returns the one configured final viewing pose for an alliance and HIVE side. */
    public static Pose2d viewingPose(HiveAlliance alliance, FieldSide side) {
        double heading = alliance == HiveAlliance.RED ? Math.PI : 0;
        if (alliance == HiveAlliance.RED) {
            return side == FieldSide.AUDIENCE
                    ? new Pose2d(HiveCycleAutoConfig.RED_AUDIENCE_VIEW_X,
                            HiveCycleAutoConfig.RED_AUDIENCE_VIEW_Y, heading)
                    : new Pose2d(HiveCycleAutoConfig.RED_SCORING_VIEW_X,
                            HiveCycleAutoConfig.RED_SCORING_VIEW_Y, heading);
        }
        return side == FieldSide.AUDIENCE
                ? new Pose2d(HiveCycleAutoConfig.BLUE_AUDIENCE_VIEW_X,
                        HiveCycleAutoConfig.BLUE_AUDIENCE_VIEW_Y, heading)
                : new Pose2d(HiveCycleAutoConfig.BLUE_SCORING_VIEW_X,
                        HiveCycleAutoConfig.BLUE_SCORING_VIEW_Y, heading);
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
    private static PurePursuitPath aroundHivePath(String name, HiveAlliance alliance,
                                                  FieldSide source, FieldSide destination,
                                                  double heading) {
        double outsideX = mirroredX(alliance, HiveCycleAutoConfig.OUTER_SWITCH_X_ABS);
        Pose2d sourceView = viewingPose(alliance, source);
        Pose2d destinationView = viewingPose(alliance, destination);
        return configuredPath(name, heading)
                .to(outsideX, sourceView.position.y)
                .to(outsideX, destinationView.position.y)
                .to(destinationView.position.x, destinationView.position.y)
                .build();
    }

    /** Builds a route through the configured HIVE corridor and into the destination view. */
    private static PurePursuitPath throughHivePath(String name, HiveAlliance alliance,
                                                   FieldSide destination, double heading) {
        Pose2d destinationView = viewingPose(alliance, destination);
        return configuredPath(name, heading)
                .to(mirroredX(alliance, HiveCycleAutoConfig.INNER_SWITCH_X_ABS),
                        HiveCycleAutoConfig.INNER_SWITCH_Y)
                .to(destinationView.position.x, destinationView.position.y)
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

    /**
     * Mirrors an absolute X coordinate by alliance: red receives positive X and blue negative X.
     * All shared, symmetric route coordinates pass through this helper.
     */
    public static double mirroredX(HiveAlliance alliance, double absoluteX) {
        return alliance == HiveAlliance.RED ? Math.abs(absoluteX) : -Math.abs(absoluteX);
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

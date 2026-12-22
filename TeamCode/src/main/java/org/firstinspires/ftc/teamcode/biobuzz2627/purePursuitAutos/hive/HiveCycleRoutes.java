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
    public static final int PARK = 5;
    public static final int SWITCH_TO_AUDIENCE = 6;
    public static final int SWITCH_TO_SCORING = 7;

    /** Static route factory; do not instantiate. */
    private HiveCycleRoutes() {}

    /**
     * Creates the one adaptive route selected during Init.
     *
     * <p>The route keeps both viewing and shooting destinations because Limelight can send the
     * robot to either HIVE side during autonomous. In contrast, it contains only the selected
     * parking endpoint and only the selected HIVE-switch style. This prevents one Route from
     * mixing the left and right parking choices or the around and through crossing choices.</p>
     *
     * @param alliance alliance whose half of the field the robot occupies
     * @param startSide audience or far/scoring starting side
     * @param parkingSide selected left or right endpoint in the alliance parking zone
     * @param switchPath selected path around the outside or through the inside of the HIVE
     * @return complete route with a start pose matching the Init selections
     */
    public static Route create(HiveAlliance alliance, FieldSide startSide,
                               ParkingSide parkingSide, HiveSwitchPath switchPath) {
        double heading = alliance == HiveAlliance.RED ? Math.PI : 0;
        Pose2d start = startingPose(alliance, startSide);
        Pose2d audienceView = viewingPose(alliance, FieldSide.AUDIENCE);
        Pose2d scoringView = viewingPose(alliance, FieldSide.SCORING);
        Pose2d audienceShooter = shooterPose(alliance, FieldSide.AUDIENCE);
        Pose2d scoringShooter = shooterPose(alliance, FieldSide.SCORING);
        Pose2d selectedPark = parkingPose(alliance, parkingSide);

        return Route.builder(
                        String.format("Hive Cycle %s %s Park-%s %s-Hive",
                                alliance, startSide, parkingSide, switchPath),
                        alliance == HiveAlliance.RED ? Route.Alliance.RED : Route.Alliance.BLUE,
                        start)
                .description(String.format(
                        "Find a scorable HIVE CELL, switch %s, then park %s.",
                        switchPath, parkingSide))
                .follow(path("audience viewing position",
                        audienceView.position.x, audienceView.position.y, heading))
                .follow(path("scoring viewing position",
                        scoringView.position.x, scoringView.position.y, heading))
                .follow(path("audience shooter position",
                        audienceShooter.position.x, audienceShooter.position.y, heading))
                .follow(path("scoring shooter position",
                        scoringShooter.position.x, scoringShooter.position.y, heading))
                .follow(path("pickup position",
                        mirroredX(alliance, HiveCycleAutoConfig.PICKUP_X_ABS),
                        yForSide(startSide,
                                HiveCycleAutoConfig.AUDIENCE_PICKUP_Y,
                                HiveCycleAutoConfig.SCORING_PICKUP_Y), heading))
                .follow(path("park " + parkingSide.name().toLowerCase(),
                        selectedPark.position.x, selectedPark.position.y, heading))
                .follow(switchPath("switch to audience", alliance,
                        FieldSide.SCORING, FieldSide.AUDIENCE, switchPath, heading))
                .follow(switchPath("switch to scoring", alliance,
                        FieldSide.AUDIENCE, FieldSide.SCORING, switchPath, heading))
                .build();
    }

    /** Returns the explicit simulator-tested starting pose for one alliance and field side. */
    public static Pose2d startingPose(HiveAlliance alliance, FieldSide side) {
        double heading = alliance == HiveAlliance.RED ? Math.PI : 0;
        if (alliance == HiveAlliance.RED) {
            return side == FieldSide.AUDIENCE
                    ? new Pose2d(HiveCycleAutoConfig.RED_AUDIENCE_START_X,
                            HiveCycleAutoConfig.RED_AUDIENCE_START_Y, heading)
                    : new Pose2d(HiveCycleAutoConfig.RED_SCORING_START_X,
                            HiveCycleAutoConfig.RED_SCORING_START_Y, heading);
        }
        return side == FieldSide.AUDIENCE
                ? new Pose2d(HiveCycleAutoConfig.BLUE_AUDIENCE_START_X,
                        HiveCycleAutoConfig.BLUE_AUDIENCE_START_Y, heading)
                : new Pose2d(HiveCycleAutoConfig.BLUE_SCORING_START_X,
                        HiveCycleAutoConfig.BLUE_SCORING_START_Y, heading);
    }

    /** Builds only the driver-selected around-HIVE or through-HIVE side-switch path. */
    private static PurePursuitPath switchPath(String name, HiveAlliance alliance,
                                              FieldSide source, FieldSide destination,
                                              HiveSwitchPath switchPath, double heading) {
        if (switchPath == HiveSwitchPath.AROUND) {
            return aroundHivePath(name + " around hive", alliance, source, destination, heading);
        }
        return throughHivePath(name + " through hive", alliance, destination, heading);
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

    /** Returns the explicit first shooting pose for one alliance and viewing side. */
    public static Pose2d shooterPose(HiveAlliance alliance, FieldSide side) {
        double heading = alliance == HiveAlliance.RED ? Math.PI : 0;
        if (alliance == HiveAlliance.RED) {
            return side == FieldSide.AUDIENCE
                    ? new Pose2d(HiveCycleAutoConfig.RED_AUDIENCE_SHOOT_X,
                            HiveCycleAutoConfig.RED_AUDIENCE_SHOOT_Y, heading)
                    : new Pose2d(HiveCycleAutoConfig.RED_SCORING_SHOOT_X,
                            HiveCycleAutoConfig.RED_SCORING_SHOOT_Y, heading);
        }
        return side == FieldSide.AUDIENCE
                ? new Pose2d(HiveCycleAutoConfig.BLUE_AUDIENCE_SHOOT_X,
                        HiveCycleAutoConfig.BLUE_AUDIENCE_SHOOT_Y, heading)
                : new Pose2d(HiveCycleAutoConfig.BLUE_SCORING_SHOOT_X,
                        HiveCycleAutoConfig.BLUE_SCORING_SHOOT_Y, heading);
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

package org.firstinspires.ftc.teamcode.purepursuit.paths;

import com.acmerobotics.roadrunner.Pose2d;

import org.firstinspires.ftc.teamcode.purepursuit.PurePursuitPath;
import org.firstinspires.ftc.teamcode.purepursuit.Route;

/**
 * Desktop-simulator version of the adaptable HIVE autonomous.
 *
 * <p>The real OpMode chooses its branch from Limelight observations. A laptop has no HIVE camera,
 * so this route factory accepts a simulated observation and expands the same decisions into a
 * route the FieldViewer can play. Coordinates match the defaults in HiveCycleAutoConfig.</p>
 */
public final class HiveCycleSimRoutes {
    public static final String ROUTE_NAME = "Adaptable HIVE Auto (keyboard)";

    public enum Alliance { RED, BLUE }
    public enum Side { AUDIENCE, SCORING }
    public enum Parking { LEFT, RIGHT }
    public enum SwitchPath { AROUND, THROUGH }
    public enum SimulatedTag { AUDIENCE_UP, SCORING_UP, NONE }

    // These values intentionally mirror HiveCycleAutoConfig's desktop-test defaults.
    private static final double RED_AUDIENCE_START_X = 65;
    private static final double RED_AUDIENCE_START_Y = -72;
    private static final double RED_SCORING_START_X = -65;
    private static final double RED_SCORING_START_Y = -72;
    private static final double BLUE_AUDIENCE_START_X = 65;
    private static final double BLUE_AUDIENCE_START_Y = 72;
    private static final double BLUE_SCORING_START_X = -65;
    private static final double BLUE_SCORING_START_Y = 72;
    private static final double RED_AUDIENCE_VIEW_X = 40;
    private static final double RED_AUDIENCE_VIEW_Y = -72;
    private static final double RED_SCORING_VIEW_X = -40;
    private static final double RED_SCORING_VIEW_Y = -72;
    private static final double BLUE_AUDIENCE_VIEW_X = 40;
    private static final double BLUE_AUDIENCE_VIEW_Y = 72;
    private static final double BLUE_SCORING_VIEW_X = -40;
    private static final double BLUE_SCORING_VIEW_Y = 72;
    private static final double OUTER_SWITCH_X_ABS = 60;
    private static final double INNER_SWITCH_X_ABS = 42;
    private static final double INNER_SWITCH_Y = 0;
    private static final double RED_AUDIENCE_SHOOT_X = 40;
    private static final double RED_AUDIENCE_SHOOT_Y = -12;
    private static final double RED_SCORING_SHOOT_X = -40;
    private static final double RED_SCORING_SHOOT_Y = -12;
    private static final double BLUE_AUDIENCE_SHOOT_X = 40;
    private static final double BLUE_AUDIENCE_SHOOT_Y = 12;
    private static final double BLUE_SCORING_SHOOT_X = -40;
    private static final double BLUE_SCORING_SHOOT_Y = 12;
    private static final double PICKUP_X_ABS = 52;
    private static final double AUDIENCE_PICKUP_Y = -60;
    private static final double SCORING_PICKUP_Y = 60;
    private static final double RED_PARK_LEFT_X = 32;
    private static final double RED_PARK_LEFT_Y = -48;
    private static final double RED_PARK_RIGHT_X = 32;
    private static final double RED_PARK_RIGHT_Y = 48;
    private static final double BLUE_PARK_LEFT_X = -32;
    private static final double BLUE_PARK_LEFT_Y = 48;
    private static final double BLUE_PARK_RIGHT_X = -32;
    private static final double BLUE_PARK_RIGHT_Y = -48;

    private static final double MOVE_SPEED = 0.55;
    private static final double FOLLOW_DISTANCE = 12;
    private static final double POSITION_TOLERANCE = 2;
    private static final double PATH_TIMEOUT_SECONDS = 7;
    private static final double SEARCH_SECONDS = 1.2;
    private static final double SHOOT_SECONDS = 2.5;
    private static final double COLLECT_SECONDS = 1.5;

    private HiveCycleSimRoutes() {}

    /** Default route shown in the route list before any keyboard selections are changed. */
    public static Route defaultRoute() {
        return create(Alliance.BLUE, Side.AUDIENCE, Parking.LEFT, SwitchPath.AROUND,
                SimulatedTag.AUDIENCE_UP, 0);
    }

    /**
     * Builds one complete, inspectable autonomous scenario.
     *
     * <p>A valid simulated tag runs the view, shoot, collect, return-to-view cycle twice so the
     * repeating behavior is visible, then parks. NONE searches both sides twice before parking.
     * The real robot still owns the exact 20-second interrupt; this desktop plan emphasizes every
     * branch and destination that must be checked before field testing.</p>
     */
    public static Route create(Alliance alliance, Side startSide, Parking parking,
                               SwitchPath switchPath, SimulatedTag tag, double partnerWaitSeconds) {
        double heading = alliance == Alliance.RED ? Math.PI : 0;
        Route.Builder route = Route.builder(ROUTE_NAME,
                        alliance == Alliance.RED ? Route.Alliance.RED : Route.Alliance.BLUE,
                        start(alliance, startSide))
                .description("Keyboard-selected HIVE auto with a simulated Limelight result; "
                        + "runs view/search/shoot/collect cycles and then the selected park path.");

        if (partnerWaitSeconds > 0) {
            route.marker("WAIT_FOR_ALLIANCE_PARTNER", partnerWaitSeconds);
        }

        Side current = startSide;
        route.follow(path("MOVE_TO_VIEW: " + label(current), view(alliance, current), heading));
        route.marker("SEARCH_HIVE: " + label(current), SEARCH_SECONDS);

        if (tag == SimulatedTag.NONE) {
            current = opposite(current);
            route.follow(switchPath(alliance, current, switchPath, heading));
            route.marker("SEARCH_HIVE: no valid tag", SEARCH_SECONDS);
            current = opposite(current);
            route.follow(switchPath(alliance, current, switchPath, heading));
            route.marker("SEARCH_HIVE: no valid tag", SEARCH_SECONDS);
        } else {
            Side scorable = tag == SimulatedTag.AUDIENCE_UP ? Side.AUDIENCE : Side.SCORING;
            if (current != scorable) {
                current = scorable;
                route.follow(switchPath(alliance, current, switchPath, heading));
                route.marker("SEARCH_HIVE: scorable tag confirmed", SEARCH_SECONDS);
            }

            // Two copies make the return-and-repeat behavior visible in the timeline.
            for (int cycle = 1; cycle <= 2; cycle++) {
                route.follow(path("MOVE_TO_SHOOTER: cycle " + cycle,
                        shooter(alliance, current), heading));
                route.marker("SHOOT: cycle " + cycle, SHOOT_SECONDS);
                route.follow(path("MOVE_TO_PICKUP: cycle " + cycle,
                        pickup(alliance, startSide), heading));
                route.marker("COLLECT: cycle " + cycle, COLLECT_SECONDS);
                route.follow(path("RETURN_TO_VIEW: cycle " + cycle,
                        view(alliance, current), heading));
                if (cycle < 2) {
                    route.marker("SEARCH_HIVE: repeat cycle", SEARCH_SECONDS);
                }
            }
        }

        route.follow(path("PARK: " + parking,
                parking(alliance, parking), heading));
        return route.build();
    }

    private static PurePursuitPath switchPath(Alliance alliance, Side destination,
                                              SwitchPath style, double heading) {
        Pose2d target = view(alliance, destination);
        PurePursuitPath.Builder path = configuredPath(
                "MOVE_TO_OTHER_VIEW: " + style + " to " + label(destination), heading);
        if (style == SwitchPath.AROUND) {
            double outsideX = mirroredX(alliance, OUTER_SWITCH_X_ABS);
            Side source = opposite(destination);
            path.to(outsideX, view(alliance, source).position.y)
                    .to(outsideX, target.position.y);
        } else {
            path.to(mirroredX(alliance, INNER_SWITCH_X_ABS), INNER_SWITCH_Y);
        }
        return path.to(target.position.x, target.position.y).build();
    }

    private static PurePursuitPath path(String name, Pose2d destination, double heading) {
        return configuredPath(name, heading)
                .to(destination.position.x, destination.position.y)
                .build();
    }

    private static PurePursuitPath.Builder configuredPath(String name, double heading) {
        return PurePursuitPath.builder()
                .name(name)
                .moveSpeed(MOVE_SPEED)
                .followDistance(FOLLOW_DISTANCE)
                .positionTolerance(POSITION_TOLERANCE)
                .fixedHeading(heading)
                .timeout(PATH_TIMEOUT_SECONDS);
    }

    private static Pose2d view(Alliance alliance, Side side) {
        double heading = alliance == Alliance.RED ? Math.PI : 0;
        if (alliance == Alliance.RED) {
            return side == Side.AUDIENCE
                    ? new Pose2d(RED_AUDIENCE_VIEW_X, RED_AUDIENCE_VIEW_Y, heading)
                    : new Pose2d(RED_SCORING_VIEW_X, RED_SCORING_VIEW_Y, heading);
        }
        return side == Side.AUDIENCE
                ? new Pose2d(BLUE_AUDIENCE_VIEW_X, BLUE_AUDIENCE_VIEW_Y, heading)
                : new Pose2d(BLUE_SCORING_VIEW_X, BLUE_SCORING_VIEW_Y, heading);
    }

    private static Pose2d start(Alliance alliance, Side side) {
        double heading = alliance == Alliance.RED ? Math.PI : 0;
        if (alliance == Alliance.RED) {
            return side == Side.AUDIENCE
                    ? new Pose2d(RED_AUDIENCE_START_X, RED_AUDIENCE_START_Y, heading)
                    : new Pose2d(RED_SCORING_START_X, RED_SCORING_START_Y, heading);
        }
        return side == Side.AUDIENCE
                ? new Pose2d(BLUE_AUDIENCE_START_X, BLUE_AUDIENCE_START_Y, heading)
                : new Pose2d(BLUE_SCORING_START_X, BLUE_SCORING_START_Y, heading);
    }

    private static Pose2d shooter(Alliance alliance, Side side) {
        double heading = alliance == Alliance.RED ? Math.PI : 0;
        if (alliance == Alliance.RED) {
            return side == Side.AUDIENCE
                    ? new Pose2d(RED_AUDIENCE_SHOOT_X, RED_AUDIENCE_SHOOT_Y, heading)
                    : new Pose2d(RED_SCORING_SHOOT_X, RED_SCORING_SHOOT_Y, heading);
        }
        return side == Side.AUDIENCE
                ? new Pose2d(BLUE_AUDIENCE_SHOOT_X, BLUE_AUDIENCE_SHOOT_Y, heading)
                : new Pose2d(BLUE_SCORING_SHOOT_X, BLUE_SCORING_SHOOT_Y, heading);
    }

    private static Pose2d pickup(Alliance alliance, Side startSide) {
        return new Pose2d(mirroredX(alliance, PICKUP_X_ABS),
                startSide == Side.AUDIENCE ? AUDIENCE_PICKUP_Y : SCORING_PICKUP_Y,
                alliance == Alliance.RED ? Math.PI : 0);
    }

    private static Pose2d parking(Alliance alliance, Parking parking) {
        double heading = alliance == Alliance.RED ? Math.PI : 0;
        if (alliance == Alliance.RED) {
            return parking == Parking.LEFT
                    ? new Pose2d(RED_PARK_LEFT_X, RED_PARK_LEFT_Y, heading)
                    : new Pose2d(RED_PARK_RIGHT_X, RED_PARK_RIGHT_Y, heading);
        }
        return parking == Parking.LEFT
                ? new Pose2d(BLUE_PARK_LEFT_X, BLUE_PARK_LEFT_Y, heading)
                : new Pose2d(BLUE_PARK_RIGHT_X, BLUE_PARK_RIGHT_Y, heading);
    }

    private static double mirroredX(Alliance alliance, double absoluteX) {
        return alliance == Alliance.RED ? Math.abs(absoluteX) : -Math.abs(absoluteX);
    }

    private static Side opposite(Side side) {
        return side == Side.AUDIENCE ? Side.SCORING : Side.AUDIENCE;
    }

    private static String label(Side side) {
        return side == Side.AUDIENCE ? "AUDIENCE" : "FAR / SCORING";
    }
}

package org.firstinspires.ftc.teamcode.purepursuit.paths;

import com.acmerobotics.roadrunner.Pose2d;

import org.firstinspires.ftc.teamcode.purepursuit.PurePursuitPath;
import org.firstinspires.ftc.teamcode.purepursuit.Route;
import org.firstinspires.ftc.teamcode.purepursuit.Route.Alliance;
import org.firstinspires.ftc.teamcode.purepursuit.RouteSimulation;

/**
 * BioBuzz autonomous routes. These are the same start poses and moves as the Road Runner autos
 * in teamcode/biobuzzautos (tested on the starter bot), rewritten as pure pursuit paths.
 *
 * Those autos drive a tank drive with heading 0, so a lineToX towards -x was really driving
 * backwards; those legs use .reversed() here so the robot doesn't spin around first.
 */
public final class BioBuzzRoutes {
    private BioBuzzRoutes() {
    }

    /**
     * Marker name the shooter auto maps to its launch Action.
     */
    public static final String SHOOT = "shoot";
    public static final String SHOOT_1 = "shoot 1";
    public static final String SHOOT_2 = "shoot 2";
    public static final String INTAKE = "intake";

    /** Red-side Flower Park targets used by both the simulator and the real robot. */
    public static final double FLOWER_START_X = 12;
    public static final double FLOWER_START_Y = -62;
    public static final double FLOWER_FORWARD_DISTANCE = 4.5;
    /** Facing +90 degrees, driving forward toward center makes field Y increase. */
    public static final double FLOWER_CLEAR_Y = FLOWER_START_Y + FLOWER_FORWARD_DISTANCE;
    /** Facing +90 degrees, robot-left is negative field X. */
    public static final double FLOWER_PARK_X = -52;

    /** Blue-side targets mirror the red route through the center of the field. */
    public static final double BLUE_FLOWER_START_X = -FLOWER_START_X;
    public static final double BLUE_FLOWER_START_Y = -FLOWER_START_Y;
    /** Facing -90 degrees, driving forward toward center makes field Y decrease. */
    public static final double BLUE_FLOWER_CLEAR_Y =
            BLUE_FLOWER_START_Y - FLOWER_FORWARD_DISTANCE;
    /** Facing -90 degrees, robot-left is positive field X. */
    public static final double BLUE_FLOWER_PARK_X = -FLOWER_PARK_X;

    public static final double X_OFFSET = 25;

    public static final double Y_OFFSET = 12;

    /** Main Shoot starts facing field-forward (+X). */
    public static final double MAIN_SHOOT_START_X = -66;
    public static final double MAIN_SHOOT_START_Y = 12;
    /** Short movement away from the starting wall before firing. */
    public static final double MAIN_SHOOT_FORWARD_DISTANCE = 4.5;
    /** Outside lane used to pass the Hive safely while keeping heading zero. */
    public static final double MAIN_SHOOT_CLEAR_LANE_Y = 46;
    public static final double MAIN_SHOOT_PARK_X = 34;
    public static final double MAIN_SHOOT_PARK_Y = 60;

    public static final Route MAIN_SHOOT = Route.builder(
                    "Main Shoot and Park", Alliance.NONE,
                    new Pose2d(MAIN_SHOOT_START_X, MAIN_SHOOT_START_Y, Math.toRadians(0)))
            .description("Move forward, shoot, strafe clear of the Hive, then park.")
            .follow(PurePursuitPath.builder().name("move forward before shooting")
                    .followDistance(4)
                    .moveSpeed(0.3)
                    .to(MAIN_SHOOT_START_X + MAIN_SHOOT_FORWARD_DISTANCE,
                            MAIN_SHOOT_START_Y)
                    .fixedHeading(Math.toRadians(0))
                    .timeout(3)
                    .build())
            .marker(SHOOT, 4.0)
            .follow(PurePursuitPath.builder().name("strafe clear of hive")
                    .followDistance(6)
                    .moveSpeed(0.4)
                    .to(MAIN_SHOOT_START_X + MAIN_SHOOT_FORWARD_DISTANCE,
                            MAIN_SHOOT_CLEAR_LANE_Y)
                    .fixedHeading(Math.toRadians(0))
                    .timeout(6)
                    .build())
            .follow(PurePursuitPath.builder().name("drive toward parking zone")
                    .moveSpeed(0.5)
                    .to(MAIN_SHOOT_PARK_X, MAIN_SHOOT_CLEAR_LANE_Y)
                    .fixedHeading(Math.toRadians(0))
                    .timeout(10)
                    .build())
            .follow(PurePursuitPath.builder().name("strafe into parking zone")
                    .followDistance(6)
                    .moveSpeed(0.4)
                    .to(MAIN_SHOOT_PARK_X, MAIN_SHOOT_PARK_Y)
                    .fixedHeading(Math.toRadians(0))
                    .timeout(4)
                    .build())
            .build();

    public static final Route FLOWER_PARK = Route.builder(
                    "RED Flower Park",
                    Alliance.NONE,
                    new Pose2d(FLOWER_START_X, FLOWER_START_Y, Math.toRadians(90)))
            .description("Move forward 4.5 inches, then strafe left into the red parking zone.")
            .follow(PurePursuitPath.builder()
                    .name("clear flower start")
                    .followDistance(4)
                    .moveSpeed(0.3)
                    .to(FLOWER_START_X, FLOWER_CLEAR_Y)
                    .fixedHeading(Math.toRadians(90))
                    .build())
            .follow(PurePursuitPath.builder()
                    .name("strafe left into red parking zone")
                    .followDistance(6)
                    .moveSpeed(0.3)
                    .to(FLOWER_PARK_X, FLOWER_CLEAR_Y)
                    .fixedHeading(Math.toRadians(90))
                    .build())
            .build();

    public static final Route GARDEN_SHOOT = Route.builder(
                    "Garden Shoot Auto", Alliance.NONE, new Pose2d(-66, 12, Math.toRadians(0)))
            .follow(PurePursuitPath.builder().name("drive to hive")
                    .followDistance(14)
                    .to(-45, 12)
                    .fixedHeading(Math.toRadians(0))
                    .build())
            .marker(SHOOT_1, 4.0)
            .follow(PurePursuitPath.builder().name("drive to garden")
                    .followDistance(14)
                    .to(-52, 60)
                    .fixedHeading(Math.toRadians(0))
                    .build())
            .turn(Math.PI)
            .marker(INTAKE, 4.0)
            .follow(PurePursuitPath.builder().name("drive to hive")
                    .followDistance(14)
                    .to(-45, 12)
                    .reversed()
                    .fixedHeading(Math.toRadians(0))
                    .build())
            .turn(Math.PI)
            .marker(SHOOT_2, 4.0)
            .follow(PurePursuitPath.builder().name("park")
                    .followDistance(14)
                    .to(-32, 48)
                    .to(53, 63)
                    .fixedHeading(Math.toRadians(0))
                    .build())
            .build();

    public static final Route ALLIANCE_SHOOT = Route.builder(
                    "Alliance Shoot", Alliance.NONE, new Pose2d(63, 10, Math.toRadians(180)))
            .follow(PurePursuitPath.builder().name("alliance shoot copy")
                    .to(54, 10)
                    .build())
            .marker(SHOOT, 15)
            .follow(PurePursuitPath.builder().name("wait for alliance to tip hive and shoot")
                    .to(44, 39)
                    .to(44, 63)
                    .fixedHeading(Math.toRadians(180))
                    .build())
            .build();






}

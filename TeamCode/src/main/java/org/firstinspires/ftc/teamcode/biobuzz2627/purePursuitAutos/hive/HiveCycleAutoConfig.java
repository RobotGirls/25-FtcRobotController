package org.firstinspires.ftc.teamcode.biobuzz2627.purePursuitAutos.hive;

import com.acmerobotics.dashboard.config.Config;

/**
 * FTC Dashboard tuning values for {@link HiveCycleAuto}.
 *
 * <p>All coordinates are inches in the existing Pure Pursuit/Pinpoint field frame. Test and tune
 * these positions on an empty practice field before driving near a HIVE.</p>
 */
@Config
public final class HiveCycleAutoConfig {
    /** Static configuration holder; do not instantiate. */
    private HiveCycleAutoConfig() {}

    /** Absolute alliance-wall X coordinate and the two selectable starting Y coordinates. */
    public static double START_X_ABS = 66;
    public static double AUDIENCE_START_Y = -12;
    public static double SCORING_START_Y = 12;

    /** Positions where the robot stops and lets the Limelight inspect each CELL. */
    public static double VIEW_X_ABS = 52;
    public static double AUDIENCE_VIEW_Y = -20;
    public static double SCORING_VIEW_Y = 20;

    /**
     * X coordinates used when switching between viewing sides. AROUND should clear the outside
     * of the HIVE; THROUGH should line up with the safe corridor through/between its structure.
     */
    public static double AROUND_HIVE_X_ABS = 60;
    public static double THROUGH_HIVE_X_ABS = 42;
    /** Midfield Y waypoint used by the through-HIVE route. */
    public static double THROUGH_HIVE_Y = 0;

    /** Positions from which the robot launches into each upright CELL. */
    public static double SHOOT_X_ABS = 45;
    public static double AUDIENCE_SHOOT_Y = -12;
    public static double SCORING_SHOOT_Y = 12;

    /** Ball pickup positions; the chosen starting side selects the Y coordinate. */
    public static double PICKUP_X_ABS = 52;
    public static double AUDIENCE_PICKUP_Y = -60;
    public static double SCORING_PICKUP_Y = 60;

    /**
     * Red parking-zone endpoints. LEFT and RIGHT are from the red drivers' viewpoint looking
     * onto the field. Tune each endpoint independently to match the real zone.
     */
    public static double RED_PARK_LEFT_X = 32;
    public static double RED_PARK_LEFT_Y = -48;
    public static double RED_PARK_RIGHT_X = 32;
    public static double RED_PARK_RIGHT_Y = 48;

    /**
     * Blue parking-zone endpoints. They are initially mirrored from red so left/right remain
     * relative to the blue drivers' viewpoint.
     */
    public static double BLUE_PARK_LEFT_X = -32;
    public static double BLUE_PARK_LEFT_Y = 48;
    public static double BLUE_PARK_RIGHT_X = -32;
    public static double BLUE_PARK_RIGHT_Y = -48;

    /** Shared Pure Pursuit tuning for every destination path. */
    public static double MOVE_SPEED = 0.55;
    public static double FOLLOW_DISTANCE = 12;
    public static double POSITION_TOLERANCE = 2;
    public static double PATH_TIMEOUT_SECONDS = 7;

    /** How long vision, shooting, and collection states are allowed to run. */
    public static long SEARCH_TIMEOUT_MS = 1200;
    public static long SHOOT_TIME_MS = 2500;
    public static long COLLECT_TIME_MS = 1500;
    /** Park when 20 seconds have elapsed, leaving 10 seconds of the 30-second period. */
    public static long PARK_AT_MS = 20_000;

    /** Limelight target-pose roll offset; tune this if the camera is not mounted upright. */
    public static double ROLL_OFFSET_DEGREES = 0;
    /** A corrected absolute roll below this value is considered upright/scorable. */
    public static double SCORABLE_ROLL_LIMIT_DEGREES = 90;
    /** Reject tags smaller than this Limelight target-area value; zero disables the filter. */
    public static double MIN_TARGET_AREA = 0;
    /** Require several matching frames before the robot commits to a HIVE decision. */
    public static int REQUIRED_CONFIRMATIONS = 3;
}

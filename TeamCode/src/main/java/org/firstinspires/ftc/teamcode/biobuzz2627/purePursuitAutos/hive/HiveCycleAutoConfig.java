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

    // Simulator-tested starting coordinates from the Dec. 19 coordinate sheet.
    // Alliance selects the field's Y side; audience/far selects the X side.
    public static double RED_AUDIENCE_START_X = 65;
    public static double RED_AUDIENCE_START_Y = -72;
    public static double RED_SCORING_START_X = -65;
    public static double RED_SCORING_START_Y = -72;
    public static double BLUE_AUDIENCE_START_X = 65;
    public static double BLUE_AUDIENCE_START_Y = 72;
    public static double BLUE_SCORING_START_X = -65;
    public static double BLUE_SCORING_START_Y = 72;

    // Red alliance's independently tunable audience-side viewing coordinate.
    public static double RED_AUDIENCE_VIEW_X = 40;
    public static double RED_AUDIENCE_VIEW_Y = -72;

    // Red alliance's independently tunable far/scoring-side viewing coordinate.
    public static double RED_SCORING_VIEW_X = -40;
    public static double RED_SCORING_VIEW_Y = -72;

    // Blue alliance's independently tunable audience-side viewing coordinate. */
    public static double BLUE_AUDIENCE_VIEW_X = 40;
    public static double BLUE_AUDIENCE_VIEW_Y = 72;

    // Blue alliance's independently tunable far/scoring-side viewing coordinate. */
    public static double BLUE_SCORING_VIEW_X = -40;
    public static double BLUE_SCORING_VIEW_Y = 72;

    //  X coordinates used only while switching viewing sides.
    //  OUTER should clear the outside of the HIVE; INNER should line up with the safe corridor through its structure.

    public static double OUTER_SWITCH_X_ABS = 60;
    public static double INNER_SWITCH_X_ABS = 42;
    // Intermediate Y waypoint used only by the inner/through-HIVE switch route.
    public static double INNER_SWITCH_Y = 0;

    // Simulator-tested first shooting positions. These are explicit because neither alliance
    // nor field side can be represented correctly by mirroring only one coordinate.
    public static double RED_AUDIENCE_SHOOT_X = 40;
    public static double RED_AUDIENCE_SHOOT_Y = -12;
    public static double RED_SCORING_SHOOT_X = -40;
    public static double RED_SCORING_SHOOT_Y = -12;
    public static double BLUE_AUDIENCE_SHOOT_X = 40;
    public static double BLUE_AUDIENCE_SHOOT_Y = 12;
    public static double BLUE_SCORING_SHOOT_X = -40;
    public static double BLUE_SCORING_SHOOT_Y = 12;

    // Mirrored pickup positions: red uses +X, blue uses -X, and start side selects Y.
    public static double PICKUP_X_ABS = 52;
    public static double AUDIENCE_PICKUP_Y = -60;
    public static double SCORING_PICKUP_Y = 60;

    // Red parking-zone endpoints. LEFT and RIGHT are from the red drivers' viewpoint looking onto the field.
    // FIXME Tune each endpoint independently to match the real zone.
    public static double RED_PARK_LEFT_X = 32;
    public static double RED_PARK_LEFT_Y = -48;
    public static double RED_PARK_RIGHT_X = 32;
    public static double RED_PARK_RIGHT_Y = 48;

    // Blue parking-zone endpoints.
    // They are initially mirrored from red so left/right remain relative to the blue drivers' viewpoint.
    public static double BLUE_PARK_LEFT_X = -32;
    public static double BLUE_PARK_LEFT_Y = 48;
    public static double BLUE_PARK_RIGHT_X = -32;
    public static double BLUE_PARK_RIGHT_Y = -48;

    // Shared Pure Pursuit tuning for every destination path. */
    public static double MOVE_SPEED = 0.55;
    public static double FOLLOW_DISTANCE = 12;
    public static double POSITION_TOLERANCE = 2;
    public static double PATH_TIMEOUT_SECONDS = 7;

    // Optional delay after Play so an alliance partner can clear the shared route.
    // Zero skips the wait.
    // This is part of the state machine flow and is subject to the 20-second parking deadline.
    public static long ALLIANCE_PARTNER_WAIT_MS = 0;

    // How long vision, shooting, and collection states are allowed to run.
    public static long SEARCH_TIMEOUT_MS = 1200;
    public static long SHOOT_TIME_MS = 2500;
    public static long COLLECT_TIME_MS = 1500;

    // Park when 20 seconds have elapsed, leaving 10 seconds of the 30-second period.
    public static long PARK_AT_MS = 20000;

    // Limelight target-pose roll offset; tune this if the camera is not mounted upright.
    public static double ROLL_OFFSET_DEGREES = 0;
    // A corrected absolute roll (angle of elevation) below this value is considered upright/scorable.
    // FIXME: adjust the coordintes and test the roll amount in this class
    public static double SCORABLE_ROLL_LIMIT_DEGREES = 90;
    // Reject tags smaller than this Limelight target-area value; zero disables the filter.
    // FIXME test different amounts and see what works to update this variable
    public static double MIN_TARGET_AREA = 0;
    // Require several matching frames before the robot commits to a HIVE decision.
    // Determines whether the HIVE is currently tipping or not, even if it is tipping slowly
    public static int REQUIRED_CONFIRMATIONS = 3;
}

package org.firstinspires.ftc.teamcode.biobuzz2627.hiveassist;

import com.acmerobotics.dashboard.config.Config;

/** Dashboard-tunable Pinpoint, Limelight, and turret calibration for Issue 41. */
@Config
public final class HiveAssistConfig {
    /** Converts field coordinates (0..144) to Road Runner coordinates (-72..72). */
    public static final double ROAD_RUNNER_FIELD_OFFSET_IN = 72.0;

    // Initial robot pose in 0..144 inch field coordinates. Pinpoint measures motion
    // from its reset location; it cannot discover this absolute field pose by itself.
    public static double START_FIELD_X_IN = 18;
    public static double START_FIELD_Y_IN = 18;
    public static double START_HEADING_DEG = 0;
    public static double BLUE_START_FIELD_X_IN = 18;
    public static double BLUE_START_FIELD_Y_IN = 18;
    public static double BLUE_START_HEADING_DEG = 0;
    public static double RED_START_FIELD_X_IN = 126;
    public static double RED_START_FIELD_Y_IN = 18;
    public static double RED_START_HEADING_DEG = 180;

    public static int LIMELIGHT_APRILTAG_PIPELINE = 0;
    public static long TARGET_LOSS_GRACE_MS = 500;
    public static double MANUAL_DRIVE_SPEED = 0.8;

    // FieldViewer talks to this relay over the robot Wi-Fi. The relay reaches the Limelight over
    // the Control Hub's USB-Ethernet link, so the laptop never needs direct Limelight access.
    public static boolean FIELD_VIEWER_LIMELIGHT_RELAY_ENABLED = true;
    public static String LIMELIGHT_STREAM_HOST = "172.29.0.1";
    public static int LIMELIGHT_STREAM_PORT = 5800;
    public static int LIMELIGHT_RELAY_PORT = 11117;
    public static int LIMELIGHT_MIN_PIPELINE = 0;
    public static int LIMELIGHT_MAX_PIPELINE = 9;

    // Limelight turret aiming. Verify motor direction and mechanical limits before enabling.
    public static boolean TURRET_AIMING_VERIFIED = false;
    public static double TURRET_TX_SIGN = -1.0;
    public static double TURRET_KP = 0.014;
    public static double TURRET_MIN_POWER = 0.08;
    public static double TURRET_MAX_POWER = 0.35;
    public static double TURRET_ALIGNMENT_TOLERANCE_DEG = 2.0;

    // Issue 41 field-relative turret. At INIT, physically point the shooter/Limelight straight
    // forward before the encoder is zeroed. Set TURRET_AIMING_VERIFIED only after checking the
    // signs at low power. MOTOR_REVS_PER_TURRET_REV includes any external gearing.
    public static String TURRET_MOTOR_NAME = "turret";
    public static double TURRET_MOTOR_REVS_PER_TURRET_REV = 1.0;
    public static double TURRET_ENCODER_SIGN = 1.0;
    public static double TURRET_POWER_SIGN = 1.0;
    public static double TURRET_FORWARD_OFFSET_DEG = 0.0;
    public static double TURRET_COARSE_KP = 0.012;
    public static double TURRET_COARSE_KI = 0.0;
    public static double TURRET_COARSE_KD = 0.0008;
    public static double TURRET_VISION_KP = 0.014;
    public static double TURRET_VISION_KI = 0.0;
    public static double TURRET_VISION_KD = 0.0008;
    public static double TURRET_INTEGRAL_LIMIT_DEG_SECONDS = 30.0;
    public static double TURRET_COARSE_TOLERANCE_DEG = 3.0;
    public static double TURRET_MAX_VISION_TRIM_DEG = 15.0;
    public static double TURRET_OFFSET_FORWARD_IN = 0.0;
    public static double TURRET_OFFSET_LEFT_IN = 0.0;

    // Separate coordinates let each selected AprilTag cluster have a surveyed aim point. The
    // defaults aim at the same alliance Hive center until the four cluster centers are measured.
    public static double RED_ALLIANCE_AIM_X_IN = 60.0;
    public static double RED_ALLIANCE_AIM_Y_IN = 72.0;
    public static double RED_FAR_AIM_X_IN = 60.0;
    public static double RED_FAR_AIM_Y_IN = 72.0;
    public static double BLUE_ALLIANCE_AIM_X_IN = 84.0;
    public static double BLUE_ALLIANCE_AIM_Y_IN = 72.0;
    public static double BLUE_FAR_AIM_X_IN = 84.0;
    public static double BLUE_FAR_AIM_Y_IN = 72.0;

    // Calibrate these from measured shots. The range indicator stays locked until verified.
    public static boolean SHOOTING_RANGE_LIMITS_VERIFIED = false;
    public static double MIN_SHOOTING_DISTANCE_METERS = 0;
    public static double MAX_SHOOTING_DISTANCE_METERS = 0;
    public static double MIN_SHOOTING_X_METERS = 0;
    public static double MAX_SHOOTING_X_METERS = 0;

    private HiveAssistConfig() {}

    public static double startFieldX(Alliance alliance) {
        return alliance == Alliance.RED ? RED_START_FIELD_X_IN : BLUE_START_FIELD_X_IN;
    }

    public static double startFieldY(Alliance alliance) {
        return alliance == Alliance.RED ? RED_START_FIELD_Y_IN : BLUE_START_FIELD_Y_IN;
    }

    public static double startHeadingDegrees(Alliance alliance) {
        return alliance == Alliance.RED ? RED_START_HEADING_DEG : BLUE_START_HEADING_DEG;
    }

}

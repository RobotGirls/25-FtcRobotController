package org.firstinspires.ftc.teamcode.biobuzz2627.purePursuitAutos.hive;

/**
 * The two long sides of the field from which the robot can view a HIVE CELL.
 * SCORING is the far side opposite the audience.
 */
public enum FieldSide {
    AUDIENCE,
    SCORING;

    /** Returns the other viewing side so the search can move around the HIVE. */
    public FieldSide opposite() {
        return this == AUDIENCE ? SCORING : AUDIENCE;
    }
}

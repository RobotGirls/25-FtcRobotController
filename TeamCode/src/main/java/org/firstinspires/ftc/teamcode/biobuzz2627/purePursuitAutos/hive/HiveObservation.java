package org.firstinspires.ftc.teamcode.biobuzz2627.purePursuitAutos.hive;

/** One confirmed, alliance-correct HIVE CELL observation returned by the Limelight detector. */
public final class HiveObservation {
    /** Whether the observed CELL is upright/scorable or down/not scorable. */
    public enum CellState {
        UP_SCORABLE,
        DOWN_NOT_SCORABLE
    }

    /** ID of the strongest individual AprilTag used for this observation. */
    public final int tagId;
    /** Audience or far/scoring CELL identified by the tag ID. */
    public final FieldSide cellSide;
    /** Roll-based state classification. */
    public final CellState state;
    /** Camera-relative roll after applying the configured mounting offset. */
    public final double rollDegrees;
    /** Horizontal angle from the Limelight crosshair to the tag. */
    public final double txDegrees;
    /** Limelight target-area value used to choose the strongest relevant tag. */
    public final double targetArea;

    /** Creates an immutable observation; only the detector constructs these objects. */
    HiveObservation(int tagId, FieldSide cellSide, CellState state,
                    double rollDegrees, double txDegrees, double targetArea) {
        this.tagId = tagId;
        this.cellSide = cellSide;
        this.state = state;
        this.rollDegrees = rollDegrees;
        this.txDegrees = txDegrees;
        this.targetArea = targetArea;
    }

    /** Returns true only when the observed CELL is upright and suitable for shooting. */
    public boolean isScorable() {
        return state == CellState.UP_SCORABLE;
    }
}

package org.firstinspires.ftc.teamcode.biobuzz2627.hiveassist;

import com.qualcomm.robotcore.hardware.Gamepad;

/** Owns the driver's color/field-side selection and its button edge detection. */
public final class HiveTargetSelection {
    // Defaults to blue and audience
    private Alliance alliance = Alliance.BLUE;
    private FieldSide side = FieldSide.AUDIENCE;
    private boolean previousX;
    private boolean previousB;

    /** X/B select BLUE/RED. The turret TeleOp calls this only during INIT. */
    public boolean updateAlliance(Gamepad gamepad) {
        boolean changed = false;
        if (gamepad.x && !previousX && alliance != Alliance.BLUE) {
            // only changes to blue if x is pressed, x was not pressed before, and if blue is not already selected
            alliance = Alliance.BLUE;
            changed = true;
        }
        if (gamepad.b && !previousB && alliance != Alliance.RED) {
            // only changes to blue if b is pressed, b was not pressed before, and if red is not already selected
            alliance = Alliance.RED;
            changed = true;
        }
        previousX = gamepad.x;
        previousB = gamepad.b;
        return changed;
    }

    /** Left/right bumper select audience/alliance side or far side; the choice stays selected. */
    public boolean updateSideFromBumpers(Gamepad gamepad) {
        boolean changed = false;
        if (gamepad.left_bumper && !gamepad.right_bumper && side != FieldSide.AUDIENCE) {
            // only changes to audience if left bumper is pressed, left bumper was not pressed before, and if audience is not already selected
            side = FieldSide.AUDIENCE;
            changed = true;
        }
        if (gamepad.right_bumper && !gamepad.left_bumper && side != FieldSide.FAR) {
            // only changes to far if right bumper is pressed, right bumper was not pressed before, and if far is not already selected
            side = FieldSide.FAR;
            changed = true;
        }
        return changed;
    }

    public Alliance alliance() {
        return alliance;
    }

    public FieldSide side() {
        return side;
    }
    public boolean matchesTag(int id) {
        // Official SDK 12 BIOBUZZ clusters: RED SCORING 30-33, RED AUDIENCE 34-37,
        // BLUE AUDIENCE 38-41, BLUE SCORING 42-45.
        if (alliance == Alliance.RED) {
            return side == FieldSide.AUDIENCE ? between(id, 34, 37) : between(id, 30, 33);
        }
        return side == FieldSide.AUDIENCE ? between(id, 38, 41) : between(id, 42, 45);
    }

    private static boolean between(int value, int minimum, int maximum) {
        return value >= minimum && value <= maximum;
    }
}

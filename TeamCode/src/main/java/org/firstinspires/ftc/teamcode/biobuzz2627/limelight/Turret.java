package org.firstinspires.ftc.teamcode.biobuzz2627.limelight;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

/** Continuous-rotation turret used by the Limelight aiming code. */
public final class Turret {
    private static final double MAX_POWER = 0.7;

    private final CRServo servo;
    private double commandedPower;

    public Turret(HardwareMap hardwareMap) {
        servo = hardwareMap.get(CRServo.class, "turret");
    }

    public void setPower(double power) {
        commandedPower = Range.clip(power, -1.0, 1.0) * MAX_POWER;
        servo.setPower(commandedPower);
    }

    public void stop() {
        commandedPower = 0;
        servo.setPower(0);
    }

    public double getCommandedPower() {
        return commandedPower;
    }
}

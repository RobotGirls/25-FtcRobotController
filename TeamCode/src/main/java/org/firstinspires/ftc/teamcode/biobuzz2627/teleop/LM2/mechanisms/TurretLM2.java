package org.firstinspires.ftc.teamcode.biobuzz2627.teleop.LM2.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class TurretLM2 {

    DcMotor turret;
    Telemetry telemetry;

    public void init(HardwareMap hardwareMap, Telemetry telemetry1) {

        telemetry = telemetry1;

        try {
            turret = hardwareMap.get(DcMotor.class, "turret");
        } catch (Exception exception) {
            turret = null;
            telemetry1.addLine("WARNING: Turret motor not found");
        }

        if (turret != null) {
            turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            turret.setPower(0);
        }

    }

    public void stopTurret() {
        if (turret != null) {
            turret.setPower(0);
        }
    }

    public void setPower(double power) {
        if (turret != null) {
            turret.setPower(power);
        }
    }
}

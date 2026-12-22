package org.firstinspires.ftc.teamcode.biobuzz2627.teleop.turretForward;

import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class RobotHardware {

    DcMotor turret;
    DcMotorEx shooter;
    DcMotor intake;
    DcMotor transfer;

    Limelight3A limelight;

    public RobotHardware(HardwareMap hardwareMap) {
        // FIXME: update mechanisms or motors as needed
        turret = hardwareMap.get(DcMotor.class, "turret");
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        intake = hardwareMap.get(DcMotor.class, "intake");
        transfer = hardwareMap.get(DcMotor.class, "transfer");

        limelight = hardwareMap.get(Limelight3A.class, "limelight");

    }
}

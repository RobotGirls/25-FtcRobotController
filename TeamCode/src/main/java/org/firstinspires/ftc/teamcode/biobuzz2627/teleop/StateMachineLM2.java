package org.firstinspires.ftc.teamcode.biobuzz2627.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.decode2526.teleop.DECODETeleopTankDrive;

@TeleOp(name = "LM2 Teleop")
public class StateMachineLM2 extends LinearOpMode {

    public enum TeleopStates {
        INIT,
        SHOOT_OUT,
        INTAKE,
        OUTTAKE,
        TRANSFER_IN,
        TRANSFER_OUT

    }
    StateMachineLM2.TeleopStates teleopStates = TeleopStates.INIT;

    @Override
    public void runOpMode() {

        switch(teleopStates) {
            case INIT:
                break;
            case SHOOT_OUT:
                break;
        }

    }
}

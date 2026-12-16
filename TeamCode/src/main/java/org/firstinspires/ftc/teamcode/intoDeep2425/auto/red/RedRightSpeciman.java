package org.firstinspires.ftc.teamcode.intoDeep2425.auto;

// RR-specific imports

import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.ParallelAction;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.TrajectoryActionBuilder;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.MecanumDrive;

@Disabled
@Autonomous(name = "RedRightSpecimen")
public class RedRightSpeciman extends LinearOpMode {
    private boolean first = true;
    private static final double FIRST_LIFT_DOWN_POS = 50.0;
    private static final double LAST_LIFT_DOWN_POS = 100.0;
    private double currLiftPos = 0.0;

    @Override
    public void runOpMode() throws InterruptedException {
        // instantiating the robot at a specific pose
        Pose2d initialPose = new Pose2d(8, -60, Math.toRadians(90));
        MecanumDrive drive = new MecanumDrive(hardwareMap, initialPose);

        Lift lift = new Lift(hardwareMap);
        Claw claw = new Claw(hardwareMap);
        LiftPivot liftPivot = new LiftPivot(hardwareMap);
        Wrist wrist = new Wrist(hardwareMap);

        // actionBuilder builds from the drive steps passed to it
        TrajectoryActionBuilder toChamber = drive.actionBuilder(initialPose)
                .lineToY(-35);

        TrajectoryActionBuilder forwardLittle = toChamber.endTrajectory().fresh()
                .lineToY(-27);

        TrajectoryActionBuilder toWall = forwardLittle.endTrajectory().fresh()
                .lineToY(-40)
                .strafeToLinearHeading(new Vector2d(40,-60),Math.toRadians(270));

        Action toPark = forwardLittle.endTrajectory().fresh()
                .lineToY(-60)
                .strafeTo(new Vector2d(60,-60))
                .waitSeconds(1)
                .build();

        // ON INIT:
  //      Actions.runBlocking(claw.closeClaw());

        liftPivot.liftPivotUpInit();

        Action firstTraj = toChamber.build();
        Action secondTraj = forwardLittle.build();
        Action thirdTraj = forwardLittle.build();

        while (!isStopRequested() && !opModeIsActive()) {
            telemetry.addData("Robot position: ", drive.updatePoseEstimate());
            telemetry.update();
        }
        waitForStart();
        if (isStopRequested()) return;

        // IN RUNTIME
        // running the action sequence!
        Actions.runBlocking(
                new SequentialAction(
                        new ParallelAction(
                                firstTraj, // go to the chamber, push sample, park in observation zone
                                liftPivot.liftPivotUp()
                        ),
                        lift.liftUpChamber(),
                        wrist.wristSpecimen(),
                        secondTraj,
                        liftPivot.liftPivotDownLittle(),
                        claw.openClaw(),
                        wrist.wristSpecimen()

                )
        );
    }

}
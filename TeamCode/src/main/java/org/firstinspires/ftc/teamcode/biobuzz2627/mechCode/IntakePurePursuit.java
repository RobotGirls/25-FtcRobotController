package org.firstinspires.ftc.teamcode.biobuzz2627.mechCode;

import com.acmerobotics.roadrunner.Action;
import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/** Direct and Action-based intake controls shared by autonomous and TeleOp. */
public class IntakePurePursuit {
    private final DcMotor intake;
    private final ElapsedTime timer;
    private final Telemetry telemetry;

    private boolean initialized = false;


    // Maps the intake motor and establishes the robot's intake direction.
    public IntakePurePursuit(HardwareMap hardwareMap, Telemetry telemetry) {
        intake = hardwareMap.get(DcMotor.class, "intake");
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        timer = new ElapsedTime();
        this.telemetry = telemetry;
    }

    // Starts bringing balls into the robot and continues until another method changes power.
    // FIXME: adjust motor powers after testing
    public void startIntake() {
        // 1 is full speed
        intake.setPower(1);
    }

    // Reverses the intake to eject balls or clear a jam.
    public void startOuttake() {
        // 70% speed in the opposite direction
        intake.setPower(-0.7);
    }

    // Four-second nonblocking intake Action retained for existing autonomous routes
    // Nonblocking: doesn't stop the rest of the state machine
    public class IntakeArtifact implements Action {
        private boolean initialized = false;

        // Starts the intake and returns false (breaks out of loop) after four seconds.
        @Override
        // TelemetryPacket packet is an FTC Dashboard telemetry container for debugging information
        // @NonNull means the packet can never be null
        public boolean run(@NonNull TelemetryPacket packet) {
            if (!initialized) {
                intake.setPower(1);
                initialized = true;
                timer.reset();
            }
            double timerValue = timer.milliseconds();
            telemetry.addData("Intake Timer", timerValue);
            telemetry.update();
            // True: continue to run, false: break out of loop
            if (timerValue < 4000) {
                return true;
            } else {
                intake.setPower(0);
                return false;
            }
        }
    }

    /* Creates and returns a new intake Action
       The method returns something that Road Runner can repeatedly update
       Instance of the class above */
    public Action intakeArtifact() {
        return new IntakeArtifact();
    }

    /**
     * Returns a nonblocking intake Action that runs for the requested duration. This is used when
     * the intake must start and stop at the same time as the shooter and transfer in autonomous.
     */
    public Action intakeForMillis(long durationMillis) {
        if (durationMillis <= 0) {
            throw new IllegalArgumentException("durationMillis must be positive");
        }
        return new TimedIntakeAction(durationMillis);
    }

    /** One independently timed intake command suitable for a Road Runner ParallelAction. */
    private final class TimedIntakeAction implements Action {
        private final long durationMillis;
        private final ElapsedTime actionTimer = new ElapsedTime();
        private boolean started;

        private TimedIntakeAction(long durationMillis) {
            this.durationMillis = durationMillis;
        }

        @Override
        public boolean run(@NonNull TelemetryPacket packet) {
            if (!started) {
                startIntake();
                actionTimer.reset();
                started = true;
            }

            double elapsedMillis = actionTimer.milliseconds();
            packet.put("intake power", 1.0);
            packet.put("intake time (ms)", elapsedMillis);
            telemetry.addData("Intake timer", "%.0f / %d ms",
                    elapsedMillis, durationMillis);

            if (elapsedMillis < durationMillis) {
                return true;
            }

            stop();
            return false;
        }
    }

    // Five-second nonblocking reverse-intake Action retained for existing autonomous routes.
    public class OuttakeArtifact implements Action {
        private boolean initialized = false;

        /** Starts reverse power once and returns false after five seconds. */
        @Override
        public boolean run(@NonNull TelemetryPacket packet) {
            if (!initialized) {
                intake.setPower(-0.7);
                initialized = true;
                timer.reset();
            }
            double timerValue = timer.milliseconds();
            telemetry.addData("Intake Timer", timerValue);
            telemetry.update();
            if (timerValue < 5000) {
                return true;
            } else {
                intake.setPower(0);
                return false;
            }
        }
    }



    /* Creates and returns a new outtake Action
       The method returns something that Road Runner can repeatedly update
       Instance of the class above */
    public Action outtakeArtifact() {
        return new OuttakeArtifact();
    }

    // Immediately stops the intake, including when an autonomous is stopped early.
    public void stop() {
        intake.setPower(0);
    }
}

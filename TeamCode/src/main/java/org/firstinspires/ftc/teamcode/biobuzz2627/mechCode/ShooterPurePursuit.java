package org.firstinspires.ftc.teamcode.biobuzz2627.mechCode;

import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/**
 * Reusable shooter subsystem for autonomous and TeleOp.
 * TeleOp should use the direct start/stop or {@link #setShooting(boolean)} methods.
 * Autonomous can use {@link #shootForMillis(long)}, which returns a nonblocking Road Runner
 * Action compatible with the Pure Pursuit state machine.
 */
public class ShooterPurePursuit {

    private final DcMotor shooter;
    private final Telemetry telemetry;
    private final ElapsedTime timer = new ElapsedTime();

    // Maps the shooter motor and configures encoder velocity control.
    public ShooterPurePursuit(HardwareMap hardwareMap, Telemetry telemetry) {
        shooter = hardwareMap.get(DcMotor.class, "shooter");
<<<<<<< HEAD
=======
        // FIXME tune PIDF values through testing
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
>>>>>>> c42f3c5 (changed shooter speed)
        this.telemetry = telemetry;
    }

    // Starts the shooter directly; state-machine timing belongs to the autonomous OpMode.
    public void startShooting() {
        // current SHOOT_VELOCITY: -1325
        shooter.setPower(0.4);
    }

    // TeleOp-friendly control: call once per loop with the desired enabled state.
    public void setShooting(boolean enabled) {
        // Shorthand for if-else statement
        // If enabled is true, set shooter to -1325, or stop it if false
        shooter.setPower(enabled ? 0.4 : 0);
    }

    // Runs the shooter backwards to clear a jam or return a ball.
    public void startOuttake() {
        // OUTTAKE_VELOCITY is 1340
        shooter.setPower(-0.4);
    }

    // Immediately commands zero shooter velocity.
    public void stop() {
        shooter.setPower(0);
    }

    // Returns the current encoder velocity reported by the shooter motor.
    public double getVelocity() {
        return shooter.getPower();
    }
<<<<<<< HEAD

    // Adds target and measured shooter velocity to the shared telemetry packet.
    public void addTelemetry() {
        telemetry.addData("Shooter power", shooter.getPower());
=======

    // Returns whether measured velocity is within tolerance of the shoot target.

    // Adds target and measured shooter velocity to the shared telemetry packet.
    public void addTelemetry() {
        telemetry.addData("Shooter speed", shooter.getPower());
>>>>>>> c42f3c5 (changed shooter speed)
    }

    // Nonblocking (doesn't interrupt state machine) timed shooter Action used by autonomous. */
    public class ShootArtifact implements Action {
        private final long durationMillis;
        private boolean initialized = false;

        // Constructor
        // Saves how long the shooter should run
        private ShootArtifact(long durationMillis) {
            this.durationMillis = durationMillis;
        }

        // Starts once, remains active for the requested duration, then stops the motor.
        @Override
        public boolean run(@NonNull TelemetryPacket packet) {
            if (!initialized) {
                shooter.setPower(0.4);
                initialized = true;
                timer.reset();
            }
            double timerValue = timer.milliseconds();
<<<<<<< HEAD
            telemetry.addData("Shooter power", shooter.getPower());
=======
            telemetry.addData("Shooter velocity", shooter.getPower());
>>>>>>> c42f3c5 (changed shooter speed)
            telemetry.addData("Shooter Timer", timerValue);
            telemetry.update();
            if (timerValue < durationMillis) {
                return true;
            } else {
                shooter.setPower(0);
                initialized = false;
                return false;
            }
        }
    }

    // Backward-compatible four-second shooting Action used by older autonomous routines.
    // FIXME Change 4 seconds if needed
    public Action shootArtifact() {
        return shootForMillis(4000);
    }

    // Nonblocking autonomous Action; direct methods above remain available to TeleOp.
    public Action shootForMillis(long durationMillis) {
        if (durationMillis <= 0) {
            throw new IllegalArgumentException("durationMillis must be positive");
        }
        return new ShootArtifact(durationMillis);
    }
}

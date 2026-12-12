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
 *
 * <p>TeleOp should use the direct start/stop or {@link #setShooting(boolean)} methods.
 * Autonomous can use {@link #shootForMillis(long)}, which returns a nonblocking Road Runner
 * Action compatible with the Pure Pursuit state machine.</p>
 */
public class ShooterPurePursuit {
    public static final double SHOOT_VELOCITY = -1325;
    public static final double OUTTAKE_VELOCITY = 1340;

    private final DcMotorEx shooter;
    private final Telemetry telemetry;
    private final ElapsedTime timer = new ElapsedTime();

    /** Maps the {@code shooter} motor and configures encoder velocity control. */
    public ShooterPurePursuit(HardwareMap hardwareMap, Telemetry telemetry) {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setVelocityPIDFCoefficients(10, 3, 3, 2);
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        this.telemetry = telemetry;
    }

    /** Starts the shooter directly; state-machine timing belongs to the autonomous OpMode. */
    public void startShooting() {
        shooter.setVelocity(SHOOT_VELOCITY);
    }

    /** TeleOp-friendly control: call once per loop with the desired enabled state. */
    public void setShooting(boolean enabled) {
        shooter.setVelocity(enabled ? SHOOT_VELOCITY : 0);
    }

    /** Runs the shooter backwards to clear a jam or return a ball. */
    public void startOuttake() {
        shooter.setVelocity(OUTTAKE_VELOCITY);
    }

    /** Immediately commands zero shooter velocity. */
    public void stop() {
        shooter.setVelocity(0);
    }

    /** Returns the current encoder velocity reported by the shooter motor. */
    public double getVelocity() {
        return shooter.getVelocity();
    }

    /** Returns whether measured velocity is within {@code tolerance} of the shoot target. */
    public boolean isAtShootingSpeed(double tolerance) {
        return Math.abs(shooter.getVelocity() - SHOOT_VELOCITY) <= Math.abs(tolerance);
    }

    /** Adds target and measured shooter velocity to the shared telemetry packet. */
    public void addTelemetry() {
        telemetry.addData("Shooter target velocity", SHOOT_VELOCITY);
        telemetry.addData("Shooter velocity", shooter.getVelocity());
    }

    /** Nonblocking timed shooter Action used by autonomous. */
    public class ShootArtifact implements Action {
        private final long durationMillis;
        private boolean initialized = false;

        private ShootArtifact(long durationMillis) {
            this.durationMillis = durationMillis;
        }

        /** Starts once, remains active for the requested duration, then stops the motor. */
        @Override
        public boolean run(@NonNull TelemetryPacket packet) {
            if (!initialized) {
                shooter.setVelocity(SHOOT_VELOCITY);
                initialized = true;
                timer.reset();
            }
            double timerValue = timer.milliseconds();
            telemetry.addData("Shooter target velocity", SHOOT_VELOCITY);
            telemetry.addData("Shooter velocity", shooter.getVelocity());
            telemetry.addData("Shooter Timer", timerValue);
            telemetry.update();
            if (timerValue < durationMillis) {
                return true;
            } else {
                shooter.setVelocity(0);
                initialized = false;
                return false;
            }
        }
    }

    /** Backward-compatible four-second shooting Action used by older autonomous routines. */
    public Action shootArtifact() {
        return shootForMillis(4000);
    }

    /** Nonblocking autonomous Action; direct methods above remain available to TeleOp. */
    public Action shootForMillis(long durationMillis) {
        if (durationMillis <= 0) {
            throw new IllegalArgumentException("durationMillis must be positive");
        }
        return new ShootArtifact(durationMillis);
    }
}

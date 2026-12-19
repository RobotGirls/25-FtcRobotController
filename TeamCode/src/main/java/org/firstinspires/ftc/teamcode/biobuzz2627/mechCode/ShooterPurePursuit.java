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

    private final DcMotorEx shooter;
    private final Telemetry telemetry;
    private final ElapsedTime timer = new ElapsedTime();

    // Maps the shooter motor and configures encoder velocity control.
    public ShooterPurePursuit(HardwareMap hardwareMap, Telemetry telemetry) {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooter.setVelocityPIDFCoefficients(10,3,3,2);

        this.telemetry = telemetry;
    }

    // Starts the shooter directly at 0.4 power.
    public void startShooting() {
        shooter.setVelocity(1100);
    }

    // TeleOp-friendly control: call once per loop with the desired enabled state.
    public void setShooting(boolean enabled) {
        shooter.setVelocity(enabled ? 1100 : 0);
    }

    // Runs the shooter backwards to clear a jam or return a ball.
    public void startOuttake() {
        shooter.setVelocity(-1100);
    }

    // Immediately commands zero shooter velocity.
    public void stop() {
        shooter.setVelocity(0);
    }

    // Returns the current power reported by the shooter motor.
    public double getVelocity() {
        return shooter.getVelocity();
    }

    // Adds target and measured shooter velocity to the shared telemetry.
    public void addTelemetry() {
        telemetry.addData("Shooter power", shooter.getVelocity());
    }

    // Nonblocking timed shooter Action used by autonomous.
    public class ShootArtifact implements Action {
        private final long durationMillis;
        private boolean initialized = false;

        public ShootArtifact(long durationMillis) {
            this.durationMillis = durationMillis;
        }

        @Override
        public boolean run(@NonNull TelemetryPacket packet) {
            if (!initialized) {
                shooter.setPower(1000);
                initialized = true;
                timer.reset();
            }
            double timerValue = timer.milliseconds();
            telemetry.addData("Shooter power", shooter.getPower());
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

    public Action shootArtifact() {
        return new ShootArtifact(4000);
    }

    public Action shootForMillis(long durationMillis) {
        if (durationMillis <= 0) {
            throw new IllegalArgumentException("durationMillis must be positive");
        }
        return new ShootArtifact(durationMillis);
    }
}

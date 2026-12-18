package org.firstinspires.ftc.teamcode.biobuzz2627.mechCode;

import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/** Transfer-motor controls shared by autonomous routines and future TeleOp code. */
public class TransferPurePursuit {
    public static double TRANSFER_POWER = 0.7;
    public static double REVERSE_POWER = -0.7;

    private final DcMotor transfer;
    private final Telemetry telemetry;

    /** Maps the transfer motor and preserves the direction used by the previous transfer class. */
    public TransferPurePursuit(HardwareMap hardwareMap, Telemetry telemetry) {
        transfer = hardwareMap.get(DcMotor.class, "transfer");
        transfer.setDirection(DcMotorSimple.Direction.REVERSE);
        transfer.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        transfer.setPower(0);
        this.telemetry = telemetry;
    }

    /** Runs the transfer toward the intake/shooter path until another method changes its power. */
    public void startTransfer() {
        transfer.setPower(TRANSFER_POWER);
    }

    /** Reverses the transfer to clear a jam or eject a ball. */
    public void startReverse() {
        transfer.setPower(REVERSE_POWER);
    }

    /** Immediately stops the transfer motor. */
    public void stop() {
        transfer.setPower(0);
    }

    /**
     * Returns a nonblocking Action that runs the transfer for the requested duration. It can be
     * placed in a {@code ParallelAction} with the shooter or intake Action.
     */
    public Action transferForMillis(long durationMillis) {
        if (durationMillis <= 0) {
            throw new IllegalArgumentException("durationMillis must be positive");
        }
        return new TransferAction(durationMillis, TRANSFER_POWER);
    }

    /** Returns a nonblocking reverse-transfer Action for clearing jams. */
    public Action reverseForMillis(long durationMillis) {
        if (durationMillis <= 0) {
            throw new IllegalArgumentException("durationMillis must be positive");
        }
        return new TransferAction(durationMillis, REVERSE_POWER);
    }

    private final class TransferAction implements Action {
        private final long durationMillis;
        private final double power;
        private final ElapsedTime timer = new ElapsedTime();
        private boolean initialized;

        private TransferAction(long durationMillis, double power) {
            this.durationMillis = durationMillis;
            this.power = power;
        }

        @Override
        public boolean run(@NonNull TelemetryPacket packet) {
            if (!initialized) {
                transfer.setPower(power);
                timer.reset();
                initialized = true;
            }

            double elapsedMillis = timer.milliseconds();
            packet.put("transfer power", power);
            packet.put("transfer time (ms)", elapsedMillis);
            telemetry.addData("Transfer power", power);
            telemetry.addData("Transfer timer", "%.0f / %d ms",
                    elapsedMillis, durationMillis);

            if (elapsedMillis < durationMillis) {
                return true;
            }

            stop();
            initialized = false;
            return false;
        }
    }
}

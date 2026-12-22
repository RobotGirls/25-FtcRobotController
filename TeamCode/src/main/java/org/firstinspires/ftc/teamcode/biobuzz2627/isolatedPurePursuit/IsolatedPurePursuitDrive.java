package org.firstinspires.ftc.teamcode.biobuzz2627.isolatedPurePursuit;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;

import java.util.ArrayList;
import java.util.List;

/**
 * Standalone mecanum localization, Pure Pursuit, and motor mixing. No Road Runner imports.
 * Constants are public so they can be tuned from FTC Dashboard.
 */
@Config
public final class IsolatedPurePursuitDrive {
    /** Must match the configured Pinpoint odometry pod calibration. */
    public static double PINPOINT_INCHES_PER_TICK = 0.00225;
    /** Pinpoint parallel encoder y offset, in encoder ticks. */
    public static double PINPOINT_PARALLEL_Y_TICKS = 0.0;
    /** Pinpoint perpendicular encoder x offset, in encoder ticks. */
    public static double PINPOINT_PERPENDICULAR_X_TICKS = 0.0;
    public static double END_TOLERANCE_INCHES = 0.75;
    public static double DECEL_DISTANCE_INCHES = 10;
    public static double MIN_MOVE_POWER = 0.09;
    /** Safety ceiling for initial testing; raise only after localization is verified. */
    public static double MAX_MOVE_POWER = 0.25;
    public static double HEADING_KP = 1.2;
    public static double MAX_TURN_POWER = 0.30;

    public enum Result { REACHED_END, TIMED_OUT, STOPPED }

    private final DcMotorEx leftFront;
    private final DcMotorEx leftBack;
    private final DcMotorEx rightBack;
    private final DcMotorEx rightFront;
    private final GoBildaPinpointDriver pinpoint;
    private final Telemetry telemetry;
    private final IsolatedPose pose;

    private final double startX;
    private final double startY;
    private final double startHeading;

    public IsolatedPurePursuitDrive(HardwareMap hardwareMap, Telemetry telemetry,
                                    IsolatedPose startPose) {
        this.telemetry = telemetry;
        pose = startPose.copy();
        startX = startPose.x;
        startY = startPose.y;
        startHeading = startPose.heading;

        // These names match the five-inch isolated test and MecanumDrive.
        leftFront = hardwareMap.get(DcMotorEx.class, "frontLeft");
        leftBack = hardwareMap.get(DcMotorEx.class, "backLeft");
        rightBack = hardwareMap.get(DcMotorEx.class, "backRight");
        rightFront = hardwareMap.get(DcMotorEx.class, "frontRight");

        leftFront.setDirection(DcMotorSimple.Direction.REVERSE);
        leftBack.setDirection(DcMotorSimple.Direction.REVERSE);
        rightBack.setDirection(DcMotorSimple.Direction.FORWARD);
        rightFront.setDirection(DcMotorSimple.Direction.FORWARD);

        for (DcMotorEx motor : motors()) {
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            motor.setPower(0);
        }

        // This is the same direct Pinpoint setup used by the project's working localizer.
        // Pinpoint supplies x, y, and heading, so no separate hardware device named "imu" is used.
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        double mmPerTick = PINPOINT_INCHES_PER_TICK * 25.4;
        pinpoint.setEncoderResolution(1 / mmPerTick, DistanceUnit.MM);
        pinpoint.setOffsets(
                mmPerTick * PINPOINT_PARALLEL_Y_TICKS,
                mmPerTick * PINPOINT_PERPENDICULAR_X_TICKS,
                DistanceUnit.MM);
        pinpoint.setEncoderDirections(
                GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD);
        pinpoint.resetPosAndIMU();
    }

    public IsolatedPose getPose() {
        return pose.copy();
    }

    /** Updates the field pose directly from Pinpoint, without Road Runner. */
    public void updatePose() {
        pinpoint.update();
        if (pinpoint.getDeviceStatus() != GoBildaPinpointDriver.DeviceStatus.READY) {
            return;
        }

        double localX = pinpoint.getPosX(DistanceUnit.INCH);
        double localY = pinpoint.getPosY(DistanceUnit.INCH);
        double cos = Math.cos(startHeading);
        double sin = Math.sin(startHeading);

        // Pinpoint is reset to (0, 0, 0), then its local pose is transformed into
        // the field coordinate frame of this route's chosen starting pose.
        pose.x = startX + localX * cos - localY * sin;
        pose.y = startY + localX * sin + localY * cos;
        pose.heading = wrap(startHeading
                + pinpoint.getHeading(UnnormalizedAngleUnit.RADIANS));
    }

    /** Blocks inside the OpMode while following one copied path. */
    public Result follow(IsolatedPath path, ActiveCheck active) {
        List<Node> nodes = new ArrayList<>();
        nodes.add(new Node(pose.x, pose.y, 0.2, path.waypoints.get(0).lookahead));
        for (IsolatedPath.Waypoint point : path.waypoints) {
            nodes.add(new Node(point.x, point.y, point.power, point.lookahead));
        }
        Polyline line = new Polyline(nodes);
        ElapsedTime timer = new ElapsedTime();
        double progress = 0;

        while (active.isActive()) {
            updatePose();
            if (pinpoint.getDeviceStatus() != GoBildaPinpointDriver.DeviceStatus.READY) {
                stop();
                telemetry.addData("Isolated path", path.name);
                telemetry.addData("Pinpoint", pinpoint.getDeviceStatus());
                telemetry.addLine("Waiting for Pinpoint before driving");
                telemetry.update();
                continue;
            }
            Node end = nodes.get(nodes.size() - 1);
            double distanceToEnd = distance(pose.x, pose.y, end.x, end.y);
            if (distanceToEnd <= END_TOLERANCE_INCHES) {
                stop();
                return Result.REACHED_END;
            }
            if (path.timeoutSeconds > 0 && timer.seconds() >= path.timeoutSeconds) {
                stop();
                return Result.TIMED_OUT;
            }

            progress = line.closestProgress(pose.x, pose.y, progress);
            int segment = line.segmentAt(progress);
            Node settings = nodes.get(segment + 1);
            Node target = line.lookahead(pose.x, pose.y, settings.lookahead, progress);

            double dx = target.x - pose.x;
            double dy = target.y - pose.y;
            double targetDistance = Math.max(1e-6, Math.hypot(dx, dy));
            double requestedPower = Math.min(settings.power, MAX_MOVE_POWER);
            double decel = clip(distanceToEnd / DECEL_DISTANCE_INCHES, 0, 1);
            double movePower = Math.min(requestedPower,
                    Math.max(MIN_MOVE_POWER, requestedPower * decel));

            double fieldX = dx / targetDistance * movePower;
            double fieldY = dy / targetDistance * movePower;
            double forward = fieldX * Math.cos(pose.heading) + fieldY * Math.sin(pose.heading);
            double left = -fieldX * Math.sin(pose.heading) + fieldY * Math.cos(pose.heading);

            double desiredHeading = path.fixedHeading != null
                    ? path.fixedHeading : Math.atan2(dy, dx);
            double turn = clip(HEADING_KP * wrap(desiredHeading - pose.heading),
                    -MAX_TURN_POWER, MAX_TURN_POWER);
            setRobotPower(forward, left, turn);

            telemetry.addData("Isolated path", path.name);
            telemetry.addData("Pose", "x %.1f  y %.1f  h %.1f°",
                    pose.x, pose.y, Math.toDegrees(pose.heading));
            telemetry.addData("Lookahead", "x %.1f  y %.1f", target.x, target.y);
            telemetry.addData("Progress", "%.1f / %.1f in", progress, line.length);
            telemetry.addData("End distance", "%.2f in", distanceToEnd);
            telemetry.addData("Pinpoint", pinpoint.getDeviceStatus());
            telemetry.update();
        }

        stop();
        return Result.STOPPED;
    }

    public interface ActiveCheck {
        boolean isActive();
    }

    public void stop() {
        setRobotPower(0, 0, 0);
    }

    /** Robot-relative command: positive forward, left, and counter-clockwise. */
    private void setRobotPower(double forward, double left, double turn) {
        double lf = forward - left + turn;
        double lb = forward + left + turn;
        double rf = forward + left - turn;
        double rb = forward - left - turn;
        double scale = Math.max(1, Math.max(Math.max(Math.abs(lf), Math.abs(lb)),
                Math.max(Math.abs(rf), Math.abs(rb))));
        leftFront.setPower(lf / scale);
        leftBack.setPower(lb / scale);
        rightFront.setPower(rf / scale);
        rightBack.setPower(rb / scale);
    }

    private DcMotorEx[] motors() {
        return new DcMotorEx[] {leftFront, leftBack, rightBack, rightFront};
    }

    private static final class Node {
        final double x;
        final double y;
        final double power;
        final double lookahead;

        Node(double x, double y, double power, double lookahead) {
            this.x = x;
            this.y = y;
            this.power = power;
            this.lookahead = lookahead;
        }
    }

    /** Polyline projection and circle intersection: the actual Pure Pursuit geometry. */
    private static final class Polyline {
        final List<Node> nodes;
        final double[] cumulative;
        final double length;

        Polyline(List<Node> nodes) {
            this.nodes = nodes;
            cumulative = new double[nodes.size()];
            for (int i = 1; i < nodes.size(); i++) {
                cumulative[i] = cumulative[i - 1]
                        + distance(nodes.get(i - 1).x, nodes.get(i - 1).y,
                        nodes.get(i).x, nodes.get(i).y);
            }
            length = cumulative[cumulative.length - 1];
        }

        int segmentAt(double s) {
            for (int i = 0; i < nodes.size() - 1; i++) {
                if (s <= cumulative[i + 1]) return i;
            }
            return nodes.size() - 2;
        }

        double closestProgress(double x, double y, double minimum) {
            double bestS = minimum;
            double bestDistance = Double.POSITIVE_INFINITY;
            for (int i = segmentAt(minimum); i < nodes.size() - 1; i++) {
                Node a = nodes.get(i);
                Node b = nodes.get(i + 1);
                double vx = b.x - a.x;
                double vy = b.y - a.y;
                double lengthSquared = vx * vx + vy * vy;
                if (lengthSquared < 1e-9) continue;
                double t = clip(((x - a.x) * vx + (y - a.y) * vy) / lengthSquared, 0, 1);
                double px = a.x + vx * t;
                double py = a.y + vy * t;
                double s = cumulative[i] + Math.sqrt(lengthSquared) * t;
                double d = distance(x, y, px, py);
                if (s >= minimum && d < bestDistance) {
                    bestDistance = d;
                    bestS = s;
                }
            }
            return bestS;
        }

        Node lookahead(double x, double y, double radius, double minimum) {
            double bestS = -1;
            for (int i = segmentAt(minimum); i < nodes.size() - 1; i++) {
                Node a = nodes.get(i);
                Node b = nodes.get(i + 1);
                double dx = b.x - a.x;
                double dy = b.y - a.y;
                double fx = a.x - x;
                double fy = a.y - y;
                double qa = dx * dx + dy * dy;
                double qb = 2 * (fx * dx + fy * dy);
                double qc = fx * fx + fy * fy - radius * radius;
                double discriminant = qb * qb - 4 * qa * qc;
                if (qa < 1e-9 || discriminant < 0) continue;
                double root = Math.sqrt(discriminant);
                double[] candidates = {(-qb - root) / (2 * qa), (-qb + root) / (2 * qa)};
                for (double t : candidates) {
                    if (t < 0 || t > 1) continue;
                    double s = cumulative[i] + Math.sqrt(qa) * t;
                    if (s >= minimum && s > bestS) bestS = s;
                }
            }
            if (bestS < 0) bestS = Math.min(length, minimum + radius);
            return pointAt(bestS);
        }

        Node pointAt(double s) {
            int i = segmentAt(s);
            Node a = nodes.get(i);
            Node b = nodes.get(i + 1);
            double segmentLength = cumulative[i + 1] - cumulative[i];
            double t = segmentLength < 1e-9 ? 1 : clip((s - cumulative[i]) / segmentLength, 0, 1);
            return new Node(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t,
                    b.power, b.lookahead);
        }
    }

    private static double distance(double ax, double ay, double bx, double by) {
        return Math.hypot(bx - ax, by - ay);
    }

    private static double wrap(double angle) {
        return Math.atan2(Math.sin(angle), Math.cos(angle));
    }

    private static double clip(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}

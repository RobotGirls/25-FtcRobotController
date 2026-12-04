package org.team25.fieldviewer;

import com.acmerobotics.roadrunner.Pose2d;

import org.firstinspires.ftc.teamcode.purepursuit.PurePursuitPath;
import org.firstinspires.ftc.teamcode.purepursuit.Route;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A path built in the FieldViewer's path editor. The first point is the start, the rest are
 * waypoints. It can be simulated like any other route and copied out as Java to paste into
 * purepursuit/paths.
 */
final class Sketch {
    /** One waypoint; overrides apply to the segment ending here. */
    static final class Point {
        final double x, y;
        final Double speed, lookahead;
        final Boolean reversed;

        Point(double x, double y, Double speed, Double lookahead, Boolean reversed) {
            this.x = x;
            this.y = y;
            this.speed = speed;
            this.lookahead = lookahead;
            this.reversed = reversed;
        }
    }

    final List<Point> points = new ArrayList<>();
    String name = "";
    boolean reversed;
    double moveSpeed = 0.6;
    double followDistance = 16;
    /** Field headings in radians; null means "not set". */
    Double startHeading, endHeading, fixedHeading;

    void add(double x, double y, Double speed, Double lookahead, Boolean reversed) {
        points.add(new Point(x, y, speed, lookahead, reversed));
    }

    boolean isUsable() {
        return points.size() >= 2;
    }

    /** The chosen start heading, or facing the first waypoint (away from it when reversed). */
    double startHeading() {
        if (startHeading != null) {
            return startHeading;
        }
        Point a = points.get(0), b = points.get(1);
        double heading = Math.atan2(b.y - a.y, b.x - a.x) + (isReversed(b) ? Math.PI : 0);
        return Math.atan2(Math.sin(heading), Math.cos(heading));
    }

    private String displayName() {
        return name == null || name.trim().isEmpty() ? "My Route" : name.trim();
    }

    Route toRoute() {
        Point start = points.get(0);
        Route.Builder route = Route.builder("Sketch", Route.Alliance.NONE,
                        new Pose2d(start.x, start.y, startHeading()))
                .description("Built in the FieldViewer");
        int partCount = partCount();
        int part = 1;
        for (int first = 1; first < points.size(); part++) {
            boolean partReversed = isReversed(points.get(first));
            String pathName = displayName() + (partCount > 1 ? " part " + part : "");
            PurePursuitPath.Builder path = PurePursuitPath.builder().name(pathName);
            int i = first;
            while (i < points.size() && isReversed(points.get(i)) == partReversed) {
                Point p = points.get(i);
                path.moveSpeed(p.speed != null ? p.speed : moveSpeed)
                        .followDistance(p.lookahead != null ? p.lookahead : followDistance)
                        .to(p.x, p.y);
                i++;
            }
            if (partReversed) {
                path.reversed();
            }
            if (fixedHeading != null) {
                path.fixedHeading(fixedHeading);
            }
            if (i == points.size() && endHeading != null) {
                path.endHeading(endHeading);
            }
            route.follow(path.build());
            first = i;
        }
        return route.build();
    }

    /** Java to paste into BioBuzzRoutes / TestRoutes. */
    String toJava() {
        Point start = points.get(0);
        String constant = displayName().toUpperCase(Locale.US).replaceAll("[^A-Z0-9]+", "_").replaceAll("^_|_$", "");
        if (constant.isEmpty() || Character.isDigit(constant.charAt(0))) {
            constant = "ROUTE_" + constant;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("public static final Route ").append(constant).append(" = Route.builder(\n")
                .append("                \"").append(displayName().replace("\"", "'")).append("\", Alliance.NONE, new Pose2d(")
                .append(num(start.x)).append(", ").append(num(start.y)).append(", Math.toRadians(")
                .append(num(Math.toDegrees(startHeading()))).append(")))\n");

        int parts = partCount();
        int part = 1;
        for (int first = 1; first < points.size(); part++) {
            boolean partReversed = isReversed(points.get(first));
            String pathName = displayName().toLowerCase(Locale.US).replace("\"", "'")
                    + (parts > 1 ? " part " + part : "");
            sb.append("        .follow(PurePursuitPath.builder().name(\"").append(pathName).append("\")\n");
            // Each builder starts with the API defaults, so settings reset at every direction change.
            double speed = 0.6, lookahead = 16;
            int i = first;
            while (i < points.size() && isReversed(points.get(i)) == partReversed) {
                Point p = points.get(i);
                double wantSpeed = p.speed != null ? p.speed : moveSpeed;
                double wantLookahead = p.lookahead != null ? p.lookahead : followDistance;
                if (Math.abs(wantSpeed - speed) > 1e-9) {
                    sb.append("                .moveSpeed(").append(num(wantSpeed)).append(")\n");
                    speed = wantSpeed;
                }
                if (Math.abs(wantLookahead - lookahead) > 1e-9) {
                    sb.append("                .followDistance(").append(num(wantLookahead)).append(")\n");
                    lookahead = wantLookahead;
                }
                sb.append("                .to(").append(num(p.x)).append(", ").append(num(p.y)).append(")\n");
                i++;
            }
            if (partReversed) {
                sb.append("                .reversed()\n");
            }
            if (fixedHeading != null) {
                sb.append("                .fixedHeading(Math.toRadians(").append(num(Math.toDegrees(fixedHeading))).append("))\n");
            }
            if (i == points.size() && endHeading != null) {
                sb.append("                .endHeading(Math.toRadians(").append(num(Math.toDegrees(endHeading))).append("))\n");
            }
            sb.append("                .build())\n");
            first = i;
        }
        sb.append("        .build();\n");
        return sb.toString();
    }

    private boolean isReversed(Point point) {
        return point.reversed != null ? point.reversed : reversed;
    }

    private int partCount() {
        int count = 0;
        Boolean last = null;
        for (int i = 1; i < points.size(); i++) {
            boolean current = isReversed(points.get(i));
            if (last == null || current != last) {
                count++;
                last = current;
            }
        }
        return count;
    }

    /** Up to two decimals, no trailing zeros: 90, 0.65, 12.5 (89.99999 from degree math prints 90). */
    private static String num(double value) {
        double rounded = Math.round(value * 100) / 100.0;
        if (rounded == Math.rint(rounded)) {
            return String.valueOf((long) rounded);
        }
        return String.format(Locale.US, "%.2f", rounded).replaceAll("0+$", "");
    }
}

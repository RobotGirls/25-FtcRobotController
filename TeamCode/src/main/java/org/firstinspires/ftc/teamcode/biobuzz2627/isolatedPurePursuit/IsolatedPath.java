package org.firstinspires.ftc.teamcode.biobuzz2627.isolatedPurePursuit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One isolated Pure Pursuit path and its per-waypoint driving settings. */
public final class IsolatedPath {
    public static final class Waypoint {
        public final double x;
        public final double y;
        public final double power;
        public final double lookahead;

        private Waypoint(double x, double y, double power, double lookahead) {
            this.x = x;
            this.y = y;
            this.power = power;
            this.lookahead = lookahead;
        }
    }

    public final String name;
    public final List<Waypoint> waypoints;
    public final Double fixedHeading;
    public final double timeoutSeconds;

    private IsolatedPath(String name, List<Waypoint> waypoints, Double fixedHeading,
                         double timeoutSeconds) {
        this.name = name;
        this.waypoints = Collections.unmodifiableList(new ArrayList<>(waypoints));
        this.fixedHeading = fixedHeading;
        this.timeoutSeconds = timeoutSeconds;
    }

    public static Builder builder(String name) {
        return new Builder(name);
    }

    public static final class Builder {
        private final String name;
        private final List<Waypoint> waypoints = new ArrayList<>();
        private double power = 0.6;
        private double lookahead = 16;
        private Double fixedHeading;
        private double timeoutSeconds;

        private Builder(String name) {
            this.name = name;
        }

        public Builder power(double power) {
            this.power = power;
            return this;
        }

        public Builder lookahead(double inches) {
            this.lookahead = inches;
            return this;
        }

        public Builder to(double x, double y) {
            waypoints.add(new Waypoint(x, y, power, lookahead));
            return this;
        }

        public Builder fixedHeading(double radians) {
            fixedHeading = radians;
            return this;
        }

        public Builder timeout(double seconds) {
            timeoutSeconds = seconds;
            return this;
        }

        public IsolatedPath build() {
            if (waypoints.isEmpty()) {
                throw new IllegalStateException("Path needs at least one waypoint");
            }
            return new IsolatedPath(name, waypoints, fixedHeading, timeoutSeconds);
        }
    }
}

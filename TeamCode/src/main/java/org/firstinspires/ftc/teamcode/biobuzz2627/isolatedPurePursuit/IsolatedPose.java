package org.firstinspires.ftc.teamcode.biobuzz2627.isolatedPurePursuit;

/** Small field pose type so the isolated implementation does not depend on Road Runner. */
public final class IsolatedPose {
    public double x;
    public double y;
    public double heading;

    public IsolatedPose(double x, double y, double heading) {
        this.x = x;
        this.y = y;
        this.heading = heading;
    }

    public IsolatedPose copy() {
        return new IsolatedPose(x, y, heading);
    }
}

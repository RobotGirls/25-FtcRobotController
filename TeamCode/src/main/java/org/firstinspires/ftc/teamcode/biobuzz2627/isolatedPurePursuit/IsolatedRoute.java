package org.firstinspires.ftc.teamcode.biobuzz2627.isolatedPurePursuit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Route container independent of Road Runner's Pose2d and Action types. */
public final class IsolatedRoute {
    public final String name;
    public final IsolatedPose startPose;
    public final List<IsolatedPath> paths;

    private IsolatedRoute(String name, IsolatedPose startPose, List<IsolatedPath> paths) {
        this.name = name;
        this.startPose = startPose.copy();
        this.paths = Collections.unmodifiableList(new ArrayList<>(paths));
    }

    public static Builder builder(String name, IsolatedPose startPose) {
        return new Builder(name, startPose);
    }

    public static final class Builder {
        private final String name;
        private final IsolatedPose startPose;
        private final List<IsolatedPath> paths = new ArrayList<>();

        private Builder(String name, IsolatedPose startPose) {
            this.name = name;
            this.startPose = startPose;
        }

        public Builder follow(IsolatedPath path) {
            paths.add(path);
            return this;
        }

        public IsolatedRoute build() {
            return new IsolatedRoute(name, startPose, paths);
        }
    }
}

package org.firstinspires.ftc.teamcode.biobuzz2627.isolatedPurePursuit;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

/** Runs copied isolated routes sequentially with direct Pinpoint localization and no Road Runner. */
public abstract class IsolatedPurePursuitAutoBase extends LinearOpMode {
    protected abstract IsolatedRoute route();

    @Override
    public final void runOpMode() {
        IsolatedRoute route = route();
        IsolatedPurePursuitDrive drive = new IsolatedPurePursuitDrive(
                hardwareMap, telemetry, route.startPose);

        telemetry.addData("Route", route.name);
        telemetry.addLine("ISOLATED PP: no Road Runner classes or Actions");
        telemetry.addLine("Localization: direct Pinpoint device named 'pinpoint'");
        telemetry.update();
        waitForStart();
        if (isStopRequested()) return;

        try {
            for (IsolatedPath path : route.paths) {
                IsolatedPurePursuitDrive.Result result = drive.follow(path, this::opModeIsActive);
                if (result != IsolatedPurePursuitDrive.Result.REACHED_END) {
                    telemetry.addData("Route stopped", "%s: %s", path.name, result);
                    telemetry.update();
                    sleep(1500);
                    return;
                }
            }
            telemetry.addLine("Isolated route complete");
            telemetry.update();
        } finally {
            drive.stop();
        }
    }
}

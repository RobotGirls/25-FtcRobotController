# HIVE Cycle Autonomous

`HiveCycleAuto` is the only Driver Station OpMode in this package. It contains the complete
game-specific state machine and inherits the common nonblocking OpMode loop from
`PurePursuitAutoBase`.

## Init controls

- Gamepad 1 `X`: blue alliance
- Gamepad 1 `B`: red alliance
- Gamepad 1 D-pad down: audience starting side
- Gamepad 1 D-pad up: far/scoring-table starting side
- Gamepad 1 D-pad left: left parking endpoint
- Gamepad 1 D-pad right: right parking endpoint
- Gamepad 1 left bumper: go around the HIVE when switching viewing sides
- Gamepad 1 right bumper: go through the configured HIVE corridor

Parking left/right are defined from the selected alliance's Driver Station while looking onto
the field.

Changing alliance or starting side rebuilds the route and updates the Pinpoint start pose.
Changing alliance also switches the Limelight pipeline. Both parking endpoints are already in
the active alliance route, so changing only left/right does not need to reset localization.

## Parking endpoints and telemetry

Each alliance has two independently tunable endpoints in `HiveCycleAutoConfig`:

| Zone | Endpoint | Default target |
| --- | --- | --- |
| Red | Left | `(32, -48)` |
| Red | Right | `(32, 48)` |
| Blue | Left | `(-32, 48)` |
| Blue | Right | `(-32, -48)` |

The defaults mirror the two alliances. Tune all four targets on the real field because the best
robot-center coordinates depend on robot dimensions and the desired clearance from field parts.

During Init and autonomous, telemetry shows:

- selected colored parking zone and left/right endpoint;
- exact target X, Y, and heading;
- current Pinpoint X, Y, and heading;
- time remaining until the 20-second parking transition.
- selected AROUND/THROUGH HIVE switch style and its alliance-mirrored clearance waypoint.

When parking begins, Pure Pursuit anchors the chosen parking path at the robot's live Pinpoint
position. It therefore generates a path from wherever the robot is when the parking timer fires,
not from a hard-coded previous state.

## Switching viewing sides

Both directions are available for both path styles:

- around HIVE to audience;
- around HIVE to far/scoring;
- through HIVE to audience;
- through HIVE to far/scoring.

The around route first moves to `AROUND_HIVE_X_ABS`, crosses beside the HIVE while holding that
clearance X, and then returns to the destination viewing point. The through route moves through
`(THROUGH_HIVE_X_ABS, THROUGH_HIVE_Y)` before reaching the destination view. Alliance mirroring
automatically changes the sign of X.

These waypoints are estimates and must be tuned against the real HIVE and robot footprint.
Select AROUND until the through corridor has been measured and tested safely.

## State flow

1. Drive to the selected viewing position.
2. Ask `LimelightHiveDetector` for a confirmed observation.
3. If the CELL is upright, drive to its shooter position and shoot.
4. If it is down or no valid tag is confirmed before the timeout, view the opposite side.
5. After shooting, run the intake while driving to the pickup position.
6. Return to the last viewing position and repeat.
7. At 20 seconds, interrupt the cycle and drive from the live robot position to the selected
   left/right endpoint in the selected alliance's colored parking zone.

## Class responsibilities

- `HiveCycleAuto`: Init selection, mechanisms, state machine, and cleanup.
- `HiveCycleRoutes`: Creates mirrored Pure Pursuit destinations and start poses.
- `HiveCycleAutoConfig`: Dashboard-tunable positions, timings, and vision thresholds.
- `LimelightHiveDetector`: Filters alliance/side tags and classifies CELL roll.
- `HiveObservation`: Immutable confirmed vision result.
- `HiveAlliance`: Red/blue selection.
- `FieldSide`: Audience/far-side selection and side switching.
- `ParkingSide`: Left/right parking endpoint selection.
- `HiveSwitchPath`: Around/through HIVE side-switch selection.

## Limelight assumptions

- Hardware name: `limelight`
- Pipeline 0: blue BIOBUZZ tags
- Pipeline 1: red BIOBUZZ tags
- AprilTag family: 36h11
- Full 3D targeting enabled so target-pose roll is available

Tune the coordinates and roll offset on an empty practice field before driving near a HIVE.

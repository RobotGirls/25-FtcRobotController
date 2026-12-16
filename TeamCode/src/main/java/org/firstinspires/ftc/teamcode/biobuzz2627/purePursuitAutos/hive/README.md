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

## Alliance-partner wait

Set `HiveCycleAutoConfig.ALLIANCE_PARTNER_WAIT_MS` to the desired delay before the robot begins
its first drive. Examples:

- `0`: start immediately;
- `1000`: wait 1 second;
- `3000`: wait 3 seconds.

The wait is a nonblocking state, so telemetry, Stop handling, and the autonomous parking deadline
continue updating. It is shown in Init telemetry and as a live countdown after Play.

## Alliance coordinate handling

All destinations account for the selected alliance:

- viewing coordinates: four explicit red/blue audience/far X/Y targets;
- parking coordinates: four explicit red/blue left/right X/Y targets;
- start, shooter, pickup, and inner/outer switch X coordinates: mirrored through field X using
  `HiveCycleRoutes.mirroredX()` (positive for red, negative for blue);
- shared audience/far Y coordinates are used for the currently mirrored start, shooter, and
  pickup routes.

This provides safe mirroring now while still allowing viewing and parking points—the locations
most likely to need different camera or clearance tuning—to be adjusted independently.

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
- both final viewing targets during Init and the active side's single target during autonomous.

When parking begins, Pure Pursuit anchors the chosen parking path at the robot's live Pinpoint
position. It therefore generates a path from wherever the robot is when the parking timer fires,
not from a hard-coded previous state.

## Switching viewing sides

Both directions are available for both path styles:

- around HIVE to audience;
- around HIVE to far/scoring;
- through HIVE to audience;
- through HIVE to far/scoring.

There is exactly one independently tunable final viewing coordinate for each alliance and side:

- red audience: `(RED_AUDIENCE_VIEW_X, RED_AUDIENCE_VIEW_Y)`;
- red far/scoring: `(RED_SCORING_VIEW_X, RED_SCORING_VIEW_Y)`;
- blue audience: `(BLUE_AUDIENCE_VIEW_X, BLUE_AUDIENCE_VIEW_Y)`;
- blue far/scoring: `(BLUE_SCORING_VIEW_X, BLUE_SCORING_VIEW_Y)`.

The inner/outer coordinates are intermediate switch waypoints only; they are never treated as
viewing positions. The around route first moves to `OUTER_SWITCH_X_ABS`, crosses beside the HIVE
while holding that clearance X, and finishes at the one destination viewing point. The through
route moves through `(INNER_SWITCH_X_ABS, INNER_SWITCH_Y)` and then finishes at that same viewing
point. The inner/outer switch waypoints still mirror X by alliance, but the four final viewing
coordinates do not; each can be tuned independently from real Limelight testing.

These waypoints are estimates and must be tuned against the real HIVE and robot footprint.
Select AROUND until the through corridor has been measured and tested safely.

## State flow

1. Optionally wait for the alliance partner, then drive to the selected viewing position.
2. Ask `LimelightHiveDetector` for a confirmed observation.
3. If the CELL is upright, drive to its shooter position and shoot.
   The shooter and transfer run together as one parallel Action.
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

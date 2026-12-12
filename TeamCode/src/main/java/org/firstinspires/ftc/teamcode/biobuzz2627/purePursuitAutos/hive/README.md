# HIVE Cycle Autonomous

`HiveCycleAuto` is the only Driver Station OpMode in this package. It contains the complete
game-specific state machine and inherits the common nonblocking OpMode loop from
`PurePursuitAutoBase`.

## Init controls

- Gamepad 1 `X`: blue alliance
- Gamepad 1 `B`: red alliance
- Gamepad 1 D-pad down: audience starting side
- Gamepad 1 D-pad up: far/scoring-table starting side

Changing a selection rebuilds the route, updates the Pinpoint start pose, and switches the
Limelight alliance pipeline when needed.

## State flow

1. Drive to the selected viewing position.
2. Ask `LimelightHiveDetector` for a confirmed observation.
3. If the CELL is upright, drive to its shooter position and shoot.
4. If it is down or no valid tag is confirmed before the timeout, view the opposite side.
5. After shooting, run the intake while driving to the pickup position.
6. Return to the last viewing position and repeat.
7. At 20 seconds, interrupt the cycle and park.

## Class responsibilities

- `HiveCycleAuto`: Init selection, mechanisms, state machine, and cleanup.
- `HiveCycleRoutes`: Creates mirrored Pure Pursuit destinations and start poses.
- `HiveCycleAutoConfig`: Dashboard-tunable positions, timings, and vision thresholds.
- `LimelightHiveDetector`: Filters alliance/side tags and classifies CELL roll.
- `HiveObservation`: Immutable confirmed vision result.
- `HiveAlliance`: Red/blue selection.
- `FieldSide`: Audience/far-side selection and side switching.

## Limelight assumptions

- Hardware name: `limelight`
- Pipeline 0: blue BIOBUZZ tags
- Pipeline 1: red BIOBUZZ tags
- AprilTag family: 36h11
- Full 3D targeting enabled so target-pose roll is available

Tune the coordinates and roll offset on an empty practice field before driving near a HIVE.

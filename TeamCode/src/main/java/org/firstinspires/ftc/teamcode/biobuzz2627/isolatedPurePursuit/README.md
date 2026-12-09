# Isolated Pure Pursuit copies

This package is separate from the existing Road Runner-backed Pure Pursuit code. It contains:

- `IsolatedBioBuzzRoutes`: copies of the active `FLOWER_PARK` and `MAIN_SHOOT` geometry.
- `IsolatedPurePursuitDrive`: direct Pinpoint localization, polyline-circle lookahead,
  heading control, and direct wheel mixing.
- `IsolatedFlowerPark` and `IsolatedMainShoot`: disabled test OpModes.

Before enabling either OpMode, test with the wheels raised. The follower gets x, y, and heading
directly from the configured `GoBildaPinpointDriver` device named `pinpoint`; it does not look for
a separate device named `imu` and does not use Road Runner's localizer wrapper. Its initial
Pinpoint calibration values match the project's existing `PinpointLocalizer`. Verify that telemetry
x/y/heading move in the expected field directions and adjust the Pinpoint encoder directions or
offset constants if the physical installation differs. Initial drive power is capped at 0.25 by
`MAX_MOVE_POWER`.

`IsolatedMainShoot` copies only the two driving paths from `MAIN_SHOOT`; the current original does
not initialize or run shooter mechanisms either.

# FieldViewer

Desktop app for watching pure pursuit on this season's (BioBuzz) field: simulate any route,
sketch new ones, or watch the real robot live over wifi.

- **UI:** TypeScript + Electron (`web/`).
- **Simulation and robot link:** a small Java backend (`src/main/java`). It runs the exact same
  `PurePursuitFollower` as the robot, so what you see is what the robot will do.

## Run it

Needs Node.js 18+ (plus the Java that comes with Android Studio).

```
cd FieldViewer/web
npm install        # first time only
npm start
```

`npm start` builds the UI, builds and starts the Java backend with Gradle, and opens the
window. The first launch takes a little longer while Gradle and Electron download.

Prefer a browser? Run `./gradlew :FieldViewer:run` from the repo root and it opens
http://localhost:2525 (run `npm run build` in `web/` once first).

## Simulate

- Pick a route on the left and **Tank** or **Mecanum**; it plays straight away.
- Scrub the timeline. The colored blocks are the route's steps (cyan paths, amber markers,
  purple turns); click one to jump to it.
- **Space** play/pause, **R** restart, **← / →** step one robot loop (Shift for ten).
- The inspector shows pose, drive powers, the current step, and the result: time, worst
  distance off the path, and any time spent overlapping the center structure (dashed red box).

On the field: cyan line = the path being followed, cyan dot = follow point (what the robot
drives toward), white ring = point the robot faces, dashed circle = lookahead, amber line =
where the robot has been.

### Adaptable HIVE autonomous scenarios

Click **Adaptable HIVE scenarios** below the route list (or choose Mecanum and select
**Adaptable HIVE Auto (keyboard)**). Its control card lets you try red
or blue alliance, audience or far start, either parking endpoint, around/through-HIVE switching,
an alliance-partner delay, and three simulated Limelight results. The matching keyboard controls
act like Gamepad 1 during Init:

- `X` / `B`: blue / red alliance;
- down / up arrow: audience / far starting side;
- left / right arrow: left / right parking endpoint;
- `Q` / `E`: around / through HIVE (keyboard versions of left/right bumper);
- `1` / `2` / `0`: audience tag up / far tag up / no valid tag.

Changing a selection immediately rebuilds and restarts the route. Arrow keys control the scenario
while this route is selected; select another route to use left/right for single-loop playback steps.

## Path editor

Click **Sketch a path** (or **Edit as sketch** on any route to start from its points). It
re-simulates as you edit.

- **On the field:** click to add a point, drag to move one, click or drag a **+** (halfway along
  each segment) to insert a point, right-click to delete. Arrow keys nudge the selected point
  1 in (Shift: 6 in); Delete removes it; ⌘/Ctrl-Z undoes.
- **Snapping** (magnet button, **S**): while you place or drag a point it snaps when it gets
  close to lining up with the points next to it (or any other point), a 45° line from its
  neighbors, the robot touching a wall, or the tile grid (seams every 24 in, centers between).
  Dashed lines show what it snapped to; otherwise it rounds to a whole inch. Hold
  **Option/Alt** to place freely. Typed values and arrow-key nudges are never snapped.
- **Waypoint list:** type exact X / Y for any point. Click a row or a point to select it.
- **Selected point:** give the segment ending there its own speed or lookahead. The direction
  toggle controls the segment starting at the selected point and going to the next point;
  direction overrides are marked with a diamond. You can also move the point up / down the path,
  insert a point after it, or delete it.
- **Path settings:** name, the default driving direction for segments, default speed and
  lookahead, a fixed start heading, a heading to turn to at the end, and (mecanum) strafing while
  facing one direction.

Each backward segment is simulated as its own exact line. When direction changes, the robot first
makes a relative 180° turn in place, then drives the whole line rear-first without rounding the
next corner or recalculating its heading from the line angle. It reaches the segment's waypoint
before releasing that heading and performing the next relative 180° turn.

**Copy Java** gives you the finished `Route` to paste into `BioBuzzRoutes` / `TestRoutes` (add
it to `Routes.ALL` so the robot's Path Tester and this viewer list it).

## Viewing tools

The toolbar on the field (top-left):

- **Zoom**: scroll at the cursor, or the + / − buttons. **Fit** (or double-click) resets.
- **Drag** to pan (Shift-drag while sketching).
- **Rotate** turns the field 90° to match where you stand. The compass bottom-left shows +X / +Y.
- **Follow** keeps the robot centered.
- **Measure**: drag a ruler for distance, angle and ΔX / ΔY in inches. Its ends snap too.
- **Camera** saves a PNG of the field.

Under the field, **graphs** show drive power and speed over time. Click them to jump to that
moment; press **G** to hide them. Press **?** for every keyboard shortcut.

## Tuning

Open **Tuning** in the right panel and drag the sliders. The simulation reruns immediately.

- **Follower** values are what the robot uses. **Copy as Java** gives you
  `PurePursuitConfig.FOLLOWER...` lines to paste into an OpMode, or set the same values live in
  FTC Dashboard.
- **Simulated robot** (top speed, response lag, friction) makes the simulator behave like your
  robot. Measure top speed with Road Runner's MaxVelocityTuner.
- **Robot size** is used for drawing and center structure contact.

Changed values are marked and remembered. **Pin run** freezes the current trail as a ghost, so
you can change tuning (or Tank / Mecanum) and compare.

## Recording matches

In **Live**, press **Record run** before the auto starts and **Stop** after. FieldViewer
automatically saves the run as a timestamped `.json` file in
`~/Documents/FieldViewer Recordings/`. Saved runs load back into **Recordings** in the sidebar the
next time FieldViewer starts and replay on the timeline with graphs and results. This is entirely
local and works while the laptop has no internet access. **Save recording…** exports another copy;
**Open recording…** loads a recording from elsewhere.

## Live

1. Connect the laptop to the robot's wifi.
2. Switch to **Live**, enter the robot address (Control Hub `192.168.43.1`, phone RC
   `192.168.49.1`), and **Connect**.
3. Run any `PP` OpMode. You'll see the Road Runner pose, the path, and the lookahead.

The backend says hello to the robot on UDP port 11116 and the robot streams frames back, so no
laptop IP is hard coded on the robot. Nothing is sent when no viewer is connected; set
`PurePursuitConfig.STREAM_TO_FIELD_VIEWER = false` to switch it off completely.

### Limelight video in Live mode

Any OpMode using `LimelightPurePursuit` starts a camera relay when it initializes its Limelight.
Use the camera-only **Limelight FieldViewer Stream** TeleOp when you do not want motors or servos
initialized. The Limelight's
MJPEG server is only visible to the Control Hub over USB Ethernet, so the relay exposes it to the
laptop on robot port `11117`; the FieldViewer backend then proxies it into the Live panel.

1. In the Limelight web UI, select **MJPEG** streaming (the FieldViewer `<img>` does not decode
   the optional WebRTC mode).
2. Connect the laptop to the robot Wi-Fi, switch FieldViewer to **Live**, and connect to the robot.
3. Initialize the PP OpMode. The video panel retries automatically while the camera boots.

Use the video layout buttons in the Live connection card:

- **Field** keeps the field in the main view and the video in the connection card.
- **Half** splits the main view evenly between the field and camera.
- **Camera** gives the camera the full main view.

### Driver Station camera preview

During OpMode INIT, open the Driver Station's three-dot menu and choose **Camera Stream**. The FTC
Driver Station preview is intentionally snapshot-based rather than continuous video; tap the image
to request a fresh Limelight frame. The custom `LimelightDriverStationStream` adapter makes this
available for OpModes that use `LimelightPurePursuit`, including **Limelight FieldViewer Stream**.

Defaults are `172.29.0.1:5800` for the first USB Limelight and `11117` for the robot relay. If the
Limelight's USB index or address is different, change `LIMELIGHT_HOST`, `LIMELIGHT_STREAM_PORT`, or
`LIMELIGHT_RELAY_PORT` in `PurePursuitConfig` (also update the FieldViewer relay-port constant if
you change `11117`). Set `STREAM_LIMELIGHT_TO_FIELD_VIEWER = false` to disable video forwarding.

## Layout

| Path | What |
| --- | --- |
| `web/src/app/` | UI: `main.ts` (app state, controls), `field.ts` (field renderer and camera), `chart.ts` (graphs), `tuning.ts`, `recording.ts`, `api.ts`, `types.ts` |
| `web/src/electron/main.ts` | Electron window; starts the Java backend |
| `web/static/` | `index.html`, `styles.css`, loading screen |
| `src/main/java/.../WebServer.java` | Backend API on `localhost:2525` (routes, simulate, live stream) |
| `src/main/java/.../FieldRenderer.java` | Dark field image, and headless PNG snapshots |

Headless pictures (no UI):

```
./gradlew :FieldViewer:run --args="--snapshot all build/snapshots"
```

package org.team25.fieldviewer;

import org.firstinspires.ftc.teamcode.purepursuit.PurePursuitPath;
import org.firstinspires.ftc.teamcode.purepursuit.Route;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class SketchTest {
    @Test
    public void directionChangesSplitOnlyTheExactSegments() {
        Sketch sketch = new Sketch();
        sketch.add(0, 0, null, null, null);
        sketch.add(12, 0, null, null, null);
        sketch.add(24, 0, 0.4, 10.0, true);
        sketch.add(36, 0, null, null, true);
        sketch.add(48, 0, null, null, false);

        Route route = sketch.toRoute();
        assertEquals(3, route.paths().size());
        assertPath(route.paths().get(0), false, 12);
        assertPath(route.paths().get(1), true, 24, 36);
        assertPath(route.paths().get(2), false, 48);
        assertEquals(0.4, route.paths().get(1).points.get(0).moveSpeed, 1e-9);
        assertEquals(10, route.paths().get(1).points.get(0).followDistance, 1e-9);
    }

    @Test
    public void segmentCanOverrideABackwardsDefault() {
        Sketch sketch = new Sketch();
        sketch.reversed = true;
        sketch.add(0, 0, null, null, null);
        sketch.add(12, 0, null, null, null);
        sketch.add(24, 0, null, null, false);

        Route route = sketch.toRoute();
        assertEquals(Math.PI, route.startPose.heading.toDouble(), 1e-9);
        assertEquals(Math.PI, route.paths().get(0).followAngle, 1e-9);
        assertEquals(0, route.paths().get(1).followAngle, 1e-9);
    }

    @Test
    public void generatedJavaContainsOneFollowPerDirectionRun() {
        Sketch sketch = new Sketch();
        sketch.name = "Direction test";
        sketch.add(0, 0, null, null, null);
        sketch.add(12, 0, null, null, null);
        sketch.add(24, 0, null, null, true);
        sketch.add(36, 0, null, null, true);

        String java = sketch.toJava();
        assertEquals(2, occurrences(java, ".follow(PurePursuitPath.builder()"));
        assertEquals(1, occurrences(java, ".reversed()"));
        assertTrue(java.contains(".to(12, 0)"));
        assertTrue(java.contains(".to(24, 0)"));
        assertTrue(java.contains(".to(36, 0)"));
        assertFalse(java.contains(".endHeading("));
    }

    private static void assertPath(PurePursuitPath path, boolean reversed, double... xs) {
        assertEquals(reversed ? Math.PI : 0, path.followAngle, 1e-9);
        assertEquals(xs.length, path.points.size());
        for (int i = 0; i < xs.length; i++) {
            assertEquals(xs[i], path.points.get(i).x, 1e-9);
        }
    }

    private static int occurrences(String text, String needle) {
        int count = 0;
        for (int at = 0; (at = text.indexOf(needle, at)) >= 0; at += needle.length()) {
            count++;
        }
        return count;
    }
}

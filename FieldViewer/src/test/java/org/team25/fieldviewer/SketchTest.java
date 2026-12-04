package org.team25.fieldviewer;

import org.firstinspires.ftc.teamcode.purepursuit.PurePursuitPath;
import org.firstinspires.ftc.teamcode.purepursuit.Route;
import org.firstinspires.ftc.teamcode.purepursuit.RouteSimulation;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class SketchTest {
    @Test
    public void directionChangesSplitOnlyTheExactSegments() {
        Sketch sketch = new Sketch();
        sketch.add(0, 0, null, null, null);
        sketch.add(12, 0, null, null, true);
        sketch.add(24, 0, 0.4, 10.0, true);
        sketch.add(36, 0, null, null, false);
        sketch.add(48, 0, null, null, null);

        Route route = sketch.toRoute();
        assertEquals(4, route.paths().size());
        assertEquals(6, route.steps.size());
        assertHalfTurn(route.steps.get(1));
        assertHalfTurn(route.steps.get(4));
        assertPath(route.paths().get(0), false, 12);
        assertPath(route.paths().get(1), true, 24);
        assertPath(route.paths().get(2), true, 36);
        assertPath(route.paths().get(3), false, 48);
        assertEquals(0.1, route.paths().get(1).positionTolerance, 1e-9);
        assertEquals(0.1, route.paths().get(2).positionTolerance, 1e-9);
        assertTrue(route.paths().get(1).holdStartHeading);
        assertTrue(route.paths().get(2).holdStartHeading);
        assertEquals(0.4, route.paths().get(1).points.get(0).moveSpeed, 1e-9);
        assertEquals(10, route.paths().get(1).points.get(0).followDistance, 1e-9);
    }

    @Test
    public void segmentCanOverrideABackwardsDefault() {
        Sketch sketch = new Sketch();
        sketch.reversed = true;
        sketch.add(0, 0, null, null, null);
        sketch.add(12, 0, null, null, false);
        sketch.add(24, 0, null, null, null);

        Route route = sketch.toRoute();
        assertEquals(0, route.startPose.heading.toDouble(), 1e-9);
        assertEquals(4, route.steps.size());
        assertHalfTurn(route.steps.get(0));
        assertHalfTurn(route.steps.get(2));
        assertEquals(Math.PI, route.paths().get(0).followAngle, 1e-9);
        assertEquals(0, route.paths().get(1).followAngle, 1e-9);
    }

    @Test
    public void generatedJavaContainsOneFollowPerDirectionRun() {
        Sketch sketch = new Sketch();
        sketch.name = "Direction test";
        sketch.add(0, 0, null, null, null);
        sketch.add(12, 0, null, null, true);
        sketch.add(24, 0, null, null, true);
        sketch.add(36, 0, null, null, null);

        String java = sketch.toJava();
        assertEquals(3, occurrences(java, ".follow(PurePursuitPath.builder()"));
        assertEquals(2, occurrences(java, ".reversed()"));
        assertEquals(2, occurrences(java, ".positionTolerance(0.1)"));
        assertEquals(2, occurrences(java, ".holdStartHeading()"));
        assertEquals(1, occurrences(java, ".turn(Math.PI)"));
        assertTrue(java.contains(".to(12, 0)"));
        assertTrue(java.contains(".to(24, 0)"));
        assertTrue(java.contains(".to(36, 0)"));
        assertFalse(java.contains(".endHeading("));
    }

    @Test
    public void simulationFinishesTurningBeforeDrivingWholeSegmentBackwards() {
        Sketch sketch = new Sketch();
        sketch.add(0, -48, null, null, true);
        sketch.add(24, -48, null, null, false);
        sketch.add(48, -48, null, null, null);

        RouteSimulation simulation = new RouteSimulation(sketch.toRoute(), false);
        while (simulation.getStepIndex() == 0 && simulation.getTime() < 10) {
            simulation.loop();
        }
        assertEquals(1, simulation.getStepIndex());
        assertEquals(0, simulation.getPose().position.x, 0.1);

        double largestHeadingError = 0;
        while (simulation.getStepIndex() == 1 && simulation.getTime() < 20) {
            simulation.loop();
            double error = simulation.getPose().heading.toDouble() - Math.PI;
            largestHeadingError = Math.max(largestHeadingError,
                    Math.abs(Math.atan2(Math.sin(error), Math.cos(error))));
        }
        assertTrue("heading changed before the backward waypoint",
                simulation.getPose().position.x >= 23.9);
        assertTrue("robot rotated while driving backwards", largestHeadingError < Math.toRadians(5));
    }

    @Test
    public void backwardSegmentDoesNotTurnBackTowardItsOwnTangent() {
        Sketch sketch = new Sketch();
        sketch.add(0, -48, null, null, null);
        sketch.add(12, -48, null, null, true);
        sketch.add(24, -44, null, null, false);
        sketch.add(36, -44, null, null, null);

        RouteSimulation simulation = new RouteSimulation(sketch.toRoute(), true);
        while (simulation.getStepIndex() < 2 && simulation.getTime() < 15) {
            simulation.loop();
        }
        assertEquals(2, simulation.getStepIndex());

        double postTurnHeading = simulation.getPose().heading.toDouble();
        double largestHeadingChange = 0;
        while (simulation.getStepIndex() == 2 && simulation.getTime() < 25) {
            simulation.loop();
            double change = simulation.getPose().heading.toDouble() - postTurnHeading;
            largestHeadingChange = Math.max(largestHeadingChange,
                    Math.abs(Math.atan2(Math.sin(change), Math.cos(change))));
        }
        assertTrue("backward path changed the post-turn heading",
                largestHeadingChange < Math.toRadians(5));
    }

    @Test
    public void backwardSegmentHoldsTheActualPostTurnHeadingNotTheRouteStartHeading() {
        Sketch sketch = new Sketch();
        sketch.add(-66, 12, null, null, null);
        sketch.add(-45, 12, null, null, null);
        sketch.add(-42, 53, null, null, null);
        sketch.add(-63, 60, null, null, true);
        sketch.add(-45, 12, null, null, false);

        RouteSimulation simulation = new RouteSimulation(sketch.toRoute(), true);
        while (simulation.getStepIndex() < 2 && simulation.getTime() < 20) {
            simulation.loop();
        }
        assertEquals(2, simulation.getStepIndex());
        double postTurnHeading = simulation.getPose().heading.toDouble();
        double largestHeadingChange = 0;
        while (simulation.getStepIndex() == 2 && simulation.getTime() < 30) {
            simulation.loop();
            double change = simulation.getPose().heading.toDouble() - postTurnHeading;
            largestHeadingChange = Math.max(largestHeadingChange,
                    Math.abs(Math.atan2(Math.sin(change), Math.cos(change))));
        }

        assertTrue("backward path returned toward the route's original heading",
                largestHeadingChange < Math.toRadians(5));
        assertTrue("next turn started before the exact waypoint",
                Math.hypot(simulation.getPose().position.x + 45,
                        simulation.getPose().position.y - 12) < 0.15);
    }

    @Test
    public void consecutiveReverseSegmentsShareOneHalfTurnAndHeading() {
        Sketch sketch = new Sketch();
        sketch.add(0, 0, null, null, true);
        sketch.add(12, 0, null, null, true);
        sketch.add(24, 4, null, null, null);

        Route route = sketch.toRoute();
        assertEquals(0, route.startPose.heading.toDouble(), 1e-9);
        assertEquals("consecutive reverse segments need one shared turn", 3, route.steps.size());
        assertHalfTurn(route.steps.get(0));
        assertTrue(route.steps.get(1) instanceof Route.Follow);
        assertTrue(route.steps.get(2) instanceof Route.Follow);

        RouteSimulation simulation = new RouteSimulation(route, true);
        while (simulation.getStepIndex() == 0 && simulation.getTime() < 10) {
            simulation.loop();
        }
        assertEquals(1, simulation.getStepIndex());
        double largestHeadingError = 0;
        while (!simulation.isFinished() && simulation.getTime() < 20) {
            simulation.loop();
            double error = simulation.getPose().heading.toDouble() - Math.PI;
            largestHeadingError = Math.max(largestHeadingError,
                    Math.abs(Math.atan2(Math.sin(error), Math.cos(error))));
        }
        assertTrue("consecutive reverse segment changed the flipped heading",
                largestHeadingError < Math.toRadians(5));
    }

    private static void assertPath(PurePursuitPath path, boolean reversed, double... xs) {
        assertEquals(reversed ? Math.PI : 0, path.followAngle, 1e-9);
        assertEquals(xs.length, path.points.size());
        for (int i = 0; i < xs.length; i++) {
            assertEquals(xs[i], path.points.get(i).x, 1e-9);
        }
    }

    private static void assertHalfTurn(Route.Step step) {
        assertTrue(step instanceof Route.Turn);
        Route.Turn turn = (Route.Turn) step;
        assertTrue(turn.relative);
        assertEquals(Math.PI, turn.heading, 1e-9);
    }

    private static int occurrences(String text, String needle) {
        int count = 0;
        for (int at = 0; (at = text.indexOf(needle, at)) >= 0; at += needle.length()) {
            count++;
        }
        return count;
    }
}

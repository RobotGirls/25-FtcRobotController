package org.firstinspires.ftc.teamcode.purepursuit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.acmerobotics.roadrunner.Vector2d;

import org.firstinspires.ftc.teamcode.purepursuit.paths.HiveCycleSimRoutes;
import org.junit.Test;

/** Checks every keyboard-selectable adaptable-auto scenario used by FieldViewer. */
public class HiveCycleSimRoutesTest {
    @Test
    public void everySelectionCombinationFinishes() {
        for (HiveCycleSimRoutes.Alliance alliance : HiveCycleSimRoutes.Alliance.values()) {
            for (HiveCycleSimRoutes.Side side : HiveCycleSimRoutes.Side.values()) {
                for (HiveCycleSimRoutes.Parking parking : HiveCycleSimRoutes.Parking.values()) {
                    for (HiveCycleSimRoutes.SwitchPath switchPath
                            : HiveCycleSimRoutes.SwitchPath.values()) {
                        for (HiveCycleSimRoutes.SimulatedTag tag
                                : HiveCycleSimRoutes.SimulatedTag.values()) {
                            Route route = HiveCycleSimRoutes.create(
                                    alliance, side, parking, switchPath, tag, 0);
                            RouteSimulation simulation = new RouteSimulation(route, true);
                            String scenario = alliance + " " + side + " " + parking + " "
                                    + switchPath + " " + tag;
                            boolean outsideAfterStart = false;
                            while (!simulation.isFinished() && simulation.getTime() < 90) {
                                simulation.loop();
                                if (PurePursuitMath.distance(simulation.getPose().position,
                                        route.startPose.position) > 3
                                        && BioBuzzField.outsideField(simulation.getPose(),
                                        BioBuzzField.ROBOT_LENGTH, BioBuzzField.ROBOT_WIDTH)) {
                                    outsideAfterStart = true;
                                }
                            }
                            assertTrue(scenario + " did not finish: " + simulation.getStatus(),
                                    simulation.isFinished());
                            assertTrue(scenario + " timed out: " + simulation.getTimedOutSteps(),
                                    simulation.getTimedOutSteps().isEmpty());
                            assertTrue(scenario + " drove outside the field after leaving start",
                                    !outsideAfterStart);
                            assertTrue(scenario + " exceeded 12 in cross-track error: "
                                            + simulation.getMaxCrossTrackError(),
                                    simulation.getMaxCrossTrackError() < 12);

                            Vector2d expectedPark = expectedPark(alliance, parking);
                            double parkingMiss = PurePursuitMath.distance(
                                    simulation.getPose().position, expectedPark);
                            assertTrue(scenario + " stopped " + parkingMiss
                                            + " in from its parking coordinate",
                                    parkingMiss < 3.5);

                            System.out.printf("%s,%s,%s,%s,%s,%.2f,%.2f,%.2f,%.2f%n",
                                    alliance, side, parking, switchPath, tag,
                                    simulation.getRouteDoneTime(), parkingMiss,
                                    simulation.getMaxCrossTrackError(),
                                    simulation.getCollisionSeconds());
                        }
                    }
                }
            }
        }
    }

    @Test
    public void partnerWaitBecomesTheFirstMarker() {
        Route route = HiveCycleSimRoutes.create(
                HiveCycleSimRoutes.Alliance.BLUE,
                HiveCycleSimRoutes.Side.AUDIENCE,
                HiveCycleSimRoutes.Parking.LEFT,
                HiveCycleSimRoutes.SwitchPath.AROUND,
                HiveCycleSimRoutes.SimulatedTag.AUDIENCE_UP,
                3.5);

        assertTrue(route.steps.get(0) instanceof Route.Marker);
        Route.Marker wait = (Route.Marker) route.steps.get(0);
        assertEquals("WAIT_FOR_ALLIANCE_PARTNER", wait.name);
        assertEquals(3.5, wait.seconds, 0);
    }

    private static Vector2d expectedPark(HiveCycleSimRoutes.Alliance alliance,
                                         HiveCycleSimRoutes.Parking parking) {
        if (alliance == HiveCycleSimRoutes.Alliance.RED) {
            return parking == HiveCycleSimRoutes.Parking.LEFT
                    ? new Vector2d(32, -48) : new Vector2d(32, 48);
        }
        return parking == HiveCycleSimRoutes.Parking.LEFT
                ? new Vector2d(-32, 48) : new Vector2d(-32, -48);
    }
}

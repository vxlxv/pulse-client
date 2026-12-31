package dev.pulse.client.modules.track;

import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrackLogicTest {
    @Test void distanceRejectsTeleportAndSumsCategories() {
        assertTrue(DistanceLogic.isTeleport(11, 0, 0));
        assertFalse(DistanceLogic.isTeleport(10, 0, 0));
        DistanceLogic distance = new DistanceLogic();
        distance.add(0, 12);
        distance.add(1, 8);
        distance.add(2, 5);
        distance.add(3, 20);
        assertEquals(45, distance.total(), 0.001);
    }

    @Test void deathCountsOnlyAliveToDeadTransition() {
        DeathCounterLogic deaths = new DeathCounterLogic();
        deaths.update(false, 500);
        assertEquals(0, deaths.deaths());
        deaths.update(true, 1000);
        assertEquals(600, deaths.survived(1600));
        deaths.update(false, 2000);
        deaths.update(false, 3000);
        assertEquals(1, deaths.deaths());
        deaths.update(true, 4000);
        assertEquals(3000, deaths.survived(7000));
        deaths.update(false, 8000);
        deaths.update(true, 9000);
        assertEquals(2, deaths.deaths());
    }

    @Test void netherDivisionFloorsNegativeCoordinates() {
        assertEquals(-1, PortalLogic.toNether(-1));
        assertEquals(-2, PortalLogic.toNether(-9));
        assertEquals(-8, PortalLogic.toOverworld(-1));
    }

    @Test void romanNumeralsAndAboveTen() {
        assertEquals("IV", TrackFormat.roman(4));
        assertEquals("X", TrackFormat.roman(10));
        assertEquals("12", TrackFormat.roman(12));
    }

    @Test void angleWrapUsesShortestSignedAngle() {
        assertEquals(170, Math.round(TrackFormat.angleTo(350, 160)));
        assertEquals(-170, Math.round(TrackFormat.angleTo(10, 200)));
        assertEquals(0, Math.round(TrackFormat.angleTo(359, 359)));
    }

    @Test void countdownPausesAndResetsWhenFinished() {
        CountdownTimer timer = new CountdownTimer();
        timer.configure(0, 10);
        timer.press(1000);
        timer.update(3000);
        timer.press(3000);
        assertFalse(timer.isRunning());
        assertEquals(8000, timer.remaining(3000));
        timer.press(4000);
        timer.update(12000);
        assertTrue(timer.isFinished());
        assertEquals(0, timer.remaining(12000));
        timer.press(13000);
        assertEquals(10000, timer.remaining(13000));
        assertFalse(timer.isRunning());
    }

    @Test void graphWindowReturnsTheRequestedWindowAndHighest() {
        GraphWindow graph = new GraphWindow();
        for (int i = 0; i < 12; i++) graph.record(i * 1000L, i + 1);
        double[] shown = graph.shown(11000, 5);
        assertEquals(5, shown.length);
        assertEquals(12, shown[4], 0.001);
        assertEquals(12, graph.highest(11000, 10), 0.001);
    }

    @Test void compassPointsWhereThePlaceIs() {
        // Looking south (+z): ahead, behind, east on the left, west on the right.
        assertEquals(0, TrackFormat.turnTo(0, 0, 10), 0.01);
        assertEquals(180, Math.abs(TrackFormat.turnTo(0, 0, -10)), 0.01);
        assertEquals(-90, TrackFormat.turnTo(0, 10, 0), 0.01);
        assertEquals(90, TrackFormat.turnTo(0, -10, 0), 0.01);
        assertEquals(0, TrackFormat.turnTo(90, -10, 0), 0.01);
        assertEquals(0, TrackFormat.turnTo(-450, 10, 0), 0.01);
    }

    @Test void oldGraphValuesDisappear() {
        GraphWindow graph = new GraphWindow();
        assertEquals(0, graph.current(900_000), 0.001);
        graph.add(1_000_000, 1);
        graph.add(1_000_400, 1);
        assertEquals(2, graph.current(1_000_900), 0.001);
        assertEquals(2, graph.current(1_001_100), 0.001);
        assertEquals(0, graph.current(1_030_100), 0.001);
        assertEquals(0, graph.highest(1_030_100, 30), 0.001);
    }

    @Test void playTimeKeepsThirtyDaysAndSurvivesDamage() {
        PlayTimeLogic time = new PlayTimeLogic();
        long day = 24 * 3_600_000L;
        for (int i = 0; i < 40; i++) time.addWorld(1000, 1_700_000_000_000L + i * day);
        time.addServer(500, 1_700_000_000_000L + 39 * day);
        PlayTimeLogic copy = new PlayTimeLogic();
        copy.read(time.toJson());
        assertEquals(40_000, copy.worldTotal());
        assertEquals(500, copy.serverTotal());
        assertEquals(1000, copy.worldToday(1_700_000_000_000L + 39 * day));
        assertEquals(30, copy.toJson().get("days").getAsJsonObject().entrySet().size());
        com.google.gson.JsonObject damaged = new com.google.gson.JsonObject();
        damaged.addProperty("totalWorld", "many");
        copy.read(damaged);
        assertEquals(0, copy.worldTotal());
    }
}

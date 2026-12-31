package dev.pulse.client.modules.track;

import org.junit.jupiter.api.Test;

import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrackLogicTest {
    @Test void midnightUsesLocalDay() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        assertFalse(MidnightLogic.crossed(0, 3600000));
        assertTrue(MidnightLogic.crossed(0, 86400000));
    }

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
        deaths.start(1000);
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
}

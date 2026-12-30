package dev.pulse.client.modules.hud;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class HudLogicTest {
    @Test void yawBecomesBearing() {
        assertEquals("S", HudFormat.compassPoint(HudFormat.bearing(0)));
        assertEquals("W", HudFormat.compassPoint(HudFormat.bearing(90)));
        assertEquals("N", HudFormat.compassPoint(HudFormat.bearing(-180)));
        assertEquals("E", HudFormat.compassPoint(HudFormat.bearing(-90 - 720)));
        assertEquals("N", HudFormat.compassPoint(359));
        assertEquals(20, HudFormat.angleBetween(350, 10), 0.001);
        assertEquals(-20, HudFormat.angleBetween(10, 350), 0.001);
    }

    @Test void formatsTimes() {
        assertEquals("0:05", HudFormat.duration(5999));
        assertEquals("1:02:03", HudFormat.duration(3723000));
        assertEquals("1:05.4", HudFormat.precise(65432));
        assertEquals("06:00", HudFormat.worldTime(0, false));
        assertEquals("12:00 PM", HudFormat.worldTime(6000, true));
        assertEquals("12:30 AM", HudFormat.worldTime(18500, true));
        assertEquals("05:59", HudFormat.worldTime(23999, false));
    }

    @Test void clicksExpireAfterOneSecond() {
        ClickCounter counter = new ClickCounter();
        counter.click(0);
        counter.click(500);
        assertEquals(2, counter.count(999));
        assertEquals(1, counter.count(1000));
        assertEquals(0, counter.count(1500));
    }

    @Test void rollingStatsForgetOldSamples() {
        RollingStats stats = new RollingStats(100);
        stats.add(1000);
        for (int i = 1; i <= 100; i++) stats.add(i);
        assertEquals(100, stats.size());
        assertEquals(1, stats.get(0));
        assertEquals(50.5, stats.average());
        assertEquals(1, stats.min());
        assertEquals(100, stats.max());
        assertEquals(100, stats.slowest(0.01));
        assertEquals(91, stats.slowest(0.1));
    }

    @Test void stopwatchKeepsLapsAcrossPauses() {
        StopwatchTimer timer = new StopwatchTimer();
        timer.toggle(1000);
        timer.lap(3000);
        timer.toggle(4000);
        timer.lap(9000);
        assertEquals(3000, timer.elapsed(9000));
        timer.toggle(10000);
        timer.lap(10500);
        assertEquals(Arrays.asList(2000L, 1500L), timer.laps());
        timer.reset();
        assertEquals(0, timer.elapsed(20000));
        assertFalse(timer.isRunning());
    }

    @Test void parsesVanillaDebugText() {
        // 1.21.11 exposes the same entity statistic with an E: prefix.
        assertEquals("120 / 5000", RenderInfo.ratio("E: 120/5000 (s) D: 8, L: 0, pC: 000"));
        assertEquals("?", RenderInfo.ratio("Chunks"));
    }

    @Test void saturationIsLimitedByFood() {
        // FoodProperties.saturation is an absolute value in 1.21.11.
        assertEquals(6.8f, SaturationHud.afterEating(12, 6, 8, 0.8f), 1e-4);
        assertEquals(12.8f, SaturationHud.afterEating(18, 12, 8, 0.8f), 1e-4);
    }
}

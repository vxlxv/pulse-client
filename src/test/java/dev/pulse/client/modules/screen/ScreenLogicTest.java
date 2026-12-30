package dev.pulse.client.modules.screen;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScreenLogicTest {
    @Test void estimatesTheTickRate() {
        TickRate rate = new TickRate();
        assertEquals(0, rate.get(0));
        for (int i = 0; i < 10; i++) rate.update(100 + i * 20, i * 2_000_000_000L);
        assertEquals(10, rate.get(18_000_000_000L), 1e-6);
        assertEquals(4, rate.get(23_000_000_000L), 1e-6);
        rate.update(5, 19_000_000_000L);
        assertEquals(0, rate.get(19_000_000_000L));
    }

    @Test void neverShowsMoreThanFullSpeed() {
        TickRate rate = new TickRate();
        rate.update(20, 0);
        rate.update(40, 900_000_000L);
        assertEquals(20, rate.get(900_000_000L), 1e-6);
    }

    @Test void alarmsOnce() {
        Alarm alarm = new Alarm();
        assertTrue(alarm.update(true));
        assertFalse(alarm.update(true));
        assertFalse(alarm.update(false));
        assertTrue(alarm.update(true));
    }

    @Test void heartbeatGetsFaster() { assertTrue(HealthAlert.interval(0.5f, 3) < HealthAlert.interval(2.5f, 3)); }

    @Test void groupsSounds() {
        assertTrue(SoundFilter.matches("mob.pig.say", "mob."));
        assertFalse(SoundFilter.matches("random.pop", "random.orb", "random.levelup"));
    }

    @Test void searchIgnoresColours() {
        assertTrue(InventorySearch.matches("sharp", Arrays.asList("Sword", "\u00a77Sharpness V")));
        assertFalse(InventorySearch.matches("bow", Arrays.asList("Sword")));
    }

    @Test void foodValues() { assertEquals(12.8f, FoodTooltip.saturation(8, 0.8f), 1e-4); }
}

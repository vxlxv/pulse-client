package dev.pulse.client.modules.screen;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ScreenExtrasTest {
    private static final long MINUTE = 60_000;

    @Test void breakIsDueAfterPlayingTimeOnly() {
        PlayClock clock = new PlayClock();
        long now = 1_000_000;
        int due = 0;
        for (int second = 0; second <= 10 * 60; second++) if (clock.update(true, now += 1000, 10)) due++;
        assertEquals(1, due);
        for (int second = 0; second < 9 * 60; second++) assertFalse(clock.update(true, now += 1000, 10));
        for (int second = 0; second < 6 * 60; second++) assertFalse(clock.update(false, now += 1000, 10));
        for (int second = 0; second < 9 * 60; second++) assertFalse(clock.update(true, now += 1000, 10), "a long pause counts as a break");
        assertFalse(clock.update(true, now + 60 * MINUTE, 10), "sleeping is not playing");
    }

    @Test void idleLimitStartsAfterTheTime() {
        assertEquals(144, IdleSaver.limit(144, 3 * MINUTE - 1, 3, 15));
        assertEquals(15, IdleSaver.limit(144, 3 * MINUTE, 3, 15));
        assertEquals(10, IdleSaver.limit(10, 3 * MINUTE, 3, 15));
    }

    @Test void durabilityTexts() {
        assertEquals("50%", DurabilityNumbers.text(781, 1561, true));
        assertEquals("1%", DurabilityNumbers.text(1, 1561, true));
        assertEquals("0%", DurabilityNumbers.text(0, 1561, true));
        assertEquals("999", DurabilityNumbers.text(999, 1561, false));
        assertEquals("1.5k", DurabilityNumbers.text(1560, 1561, false));
    }
}

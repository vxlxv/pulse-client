package dev.pulse.client.modules.screen;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlertsTest {
    @Test void nightIsAnnouncedOnce() {
        int told = 0;
        for (long time = 24000 * 7 + 12000; time < 24000 * 7 + 13000; time++) if (NightAlert.passed(time, time + 1, 12542)) told++;
        assertEquals(1, told);
        assertTrue(NightAlert.passed(12530, 12550, 12542));
        assertFalse(NightAlert.passed(12542, 12542, 12542));
        assertFalse(NightAlert.passed(1000, 13000, 12542), "a command changed the time");
        assertFalse(NightAlert.passed(13000, 1000, 12542));
    }

    @Test void onlyUsingUpIsReported() {
        assertTrue(LowStackAlert.runsOut(9, 8, 8));
        assertTrue(LowStackAlert.runsOut(64, 1, 8));
        assertFalse(LowStackAlert.runsOut(8, 7, 8));
        assertFalse(LowStackAlert.runsOut(3, 8, 8));
        assertFalse(LowStackAlert.runsOut(9, 0, 8));
    }

    @Test void alarmMinute() {
        assertTrue(AlarmClock.due(LocalTime.of(20, 0, 59), 20, 0));
        assertFalse(AlarmClock.due(LocalTime.of(20, 1), 20, 0));
        assertFalse(AlarmClock.due(LocalTime.of(8, 0), 20, 0));
    }
}

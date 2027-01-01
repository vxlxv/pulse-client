package dev.pulse.client.modules.extra;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExtraLogicTest {
    @Test void sleepBordersAndEndOfDay() {
        assertTrue(SleepTimerLogic.canSleep(12542, false, false));
        assertTrue(SleepTimerLogic.canSleep(23459, false, false));
        assertFalse(SleepTimerLogic.canSleep(12541, false, false));
        assertTrue(SleepTimerLogic.canSleep(12010, true, false));
        assertTrue(SleepTimerLogic.canSleep(23991, true, false));
        assertTrue(SleepTimerLogic.canSleep(100, false, true));
        assertEquals(0, SleepTimerLogic.ticksUntil(12542, false, false));
        assertEquals(12010, SleepTimerLogic.ticksUntil(0, true, false));
        assertEquals(12551, SleepTimerLogic.ticksUntil(23991, false, false));
        assertEquals("Now", SleepTimerLogic.format(0));
        assertEquals("1:01", SleepTimerLogic.format(1220));
        assertTrue(SleepTimerLogic.stopped(1000, 1000, 5000));
        assertFalse(SleepTimerLogic.stopped(1000, 1001, 5000));
    }

    @Test void jumpRecognitionRejectsAlternatives() {
        assertTrue(JumpCounterLogic.shouldCount(true, false, 0.333, true, false, false, false));
        assertFalse(JumpCounterLogic.shouldCount(false, false, 0.42, true, false, false, false));
        assertFalse(JumpCounterLogic.shouldCount(true, false, 0.20, true, false, false, false));
        assertFalse(JumpCounterLogic.shouldCount(true, false, 0.42, false, false, false, false));
        assertFalse(JumpCounterLogic.shouldCount(true, false, 0.42, true, true, false, false));
        assertFalse(JumpCounterLogic.shouldCount(true, false, 0.42, true, false, true, false));
        assertFalse(JumpCounterLogic.shouldCount(true, false, 0.42, true, false, false, true));
    }

    @Test void accuracyCapsHitsAndHandlesZero() {
        HitAccuracyLogic accuracy = new HitAccuracyLogic();
        assertEquals(0, HitAccuracyLogic.percent(0, 0));
        accuracy.click();
        accuracy.click();
        accuracy.hit();
        accuracy.hit();
        accuracy.hit();
        assertEquals(2, accuracy.clicks());
        assertEquals(2, accuracy.hits());
        assertEquals(100, HitAccuracyLogic.percent(4, 2));
    }

    @Test void healthChangesAndExpiry() {
        HealthLogLogic health = new HealthLogLogic();
        health.update(20, 15, 1000, 5, 5000);
        health.update(15, 17, 2000, 5, 5000);
        assertEquals(2, health.entries().size());
        assertEquals("+2", HealthLogLogic.format(health.entries().get(0).change));
        assertEquals("-5", HealthLogLogic.format(health.entries().get(1).change));
        health.prune(7001, 5, 5000);
        assertTrue(health.entries().isEmpty());
    }

    @Test void heightScaleHandlesNegativeHeights() {
        assertEquals(0, HeightScaleLogic.fraction(-64, -64, 320), 0.001);
        assertEquals(0.33, HeightScaleLogic.fraction(63, -64, 320), 0.01);
        assertEquals(1, HeightScaleLogic.fraction(320, -64, 320), 0.001);
        assertEquals(0, HeightScaleLogic.fraction(10, 10, 10), 0.001);
    }

    @Test void breathUsesAirAndFullAirHidden() {
        assertEquals(15, AirTimerLogic.remainingSeconds(300, 300));
        assertEquals(0, AirTimerLogic.remainingSeconds(-1, 300));
        assertEquals(0.5, AirTimerLogic.fraction(150, 300), 0.001);
        assertTrue(AirTimerLogic.shouldHide(false, 300, 300, false));
        assertTrue(AirTimerLogic.shouldHide(true, 100, 300, true));
        assertFalse(AirTimerLogic.shouldHide(true, 100, 300, false));
    }
}

package dev.pulse.client.modules.info;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InfoLogicTest {
    @Test void formatsMinecraftDays() {
        assertEquals(1, InfoFormat.currentDay(-24000));
        assertEquals(1, InfoFormat.currentDay(0));
        assertEquals(2, InfoFormat.currentDay(24000));
    }

    @Test void handlesNegativeChunkCoordinates() {
        assertEquals(-1, InfoFormat.chunkCoordinate(-1));
        assertEquals(-1, InfoFormat.chunkCoordinate(-16));
        assertEquals(15, InfoFormat.chunkPosition(-1));
        assertEquals(0, InfoFormat.chunkPosition(-16));
    }

    @Test void wrapsYawToMinus180Through180() {
        assertEquals(-180.0f, InfoFormat.yaw(180.0f), 0.001);
        assertEquals(179.0f, InfoFormat.yaw(-181.0f), 0.001);
        assertEquals(0.0f, InfoFormat.yaw(360.0f), 0.001);
    }

    @Test void formatsZeroToTwoDecimalAngles() {
        assertEquals("-180", InfoFormat.angle(-180.0f, 0));
        assertEquals("-180.5", InfoFormat.angle(-180.5f, 1));
        assertEquals("179.25", InfoFormat.angle(179.25f, 2));
    }

    @Test void xpCapsMatchBorders() {
        assertEquals(35, InfoFormat.xpBarCap(14));
        assertEquals(37, InfoFormat.xpBarCap(15));
        assertEquals(42, InfoFormat.xpBarCap(16));
        assertEquals(112, InfoFormat.xpBarCap(30));
        assertEquals(121, InfoFormat.xpBarCap(31));
        assertEquals(130, InfoFormat.xpBarCap(32));
    }

    @Test void xpPointsToNextAreClamped() {
        assertEquals(37, InfoFormat.xpPointsToNext(15, 0.0f, 37));
        assertEquals(0, InfoFormat.xpPointsToNext(15, 1.0f, 37));
        assertEquals(19, InfoFormat.xpPointsToNext(15, 0.5f, 37));
        assertEquals(0, InfoFormat.xpPointsToNext(15, 2.0f, 37));
    }

    @Test void protectionUsesArmorAndProtectionEpF() {
        // CombatRules 1.21.11: effective armour = clamp(armor - damage / (2 + toughness / 4), armor * 0.2, 20).
        assertEquals(0.0f, InfoFormat.protection(20, 0, 0, 0), 0.001);
        assertEquals(0.4f, InfoFormat.protection(20, 20, 0, 0), 0.001);
        assertEquals(0.88f, InfoFormat.protection(20, 20, 0, 20), 0.001);
    }

    @Test void realTimeHandlesMidnightAndTwelveHour() {
        LocalDateTime midnight = LocalDateTime.of(2026, 1, 2, 0, 5, 9);
        assertEquals("00:05", InfoFormat.realTime(midnight, false, false, false));
        assertEquals("00:05:09", InfoFormat.realTime(midnight, false, true, false));
        assertEquals("12:05 AM", InfoFormat.realTime(midnight, true, false, false));
        assertEquals("12:05:09 AM 02/01/2026", InfoFormat.realTime(midnight, true, true, true));
    }

    @Test void fallDamageIncludesJumpBoostAndBorders() {
        // LivingEntity.calculateFallDamage: floor((fallDistance + 1e-6 - safeDistance) * fallDamageMultiplier).
        assertEquals(0, InfoFormat.fallDamage(3, 3, 1));
        assertEquals(5, InfoFormat.fallDamage(8, 3, 1));
        // Jump Boost I adds one block to the safe distance.
        assertEquals(0, InfoFormat.fallDamage(4, 4, 1));
        assertEquals(4, InfoFormat.fallDamage(8, 4, 1));
        assertEquals(2, InfoFormat.fallDamage(8, 3, 0.5));
    }

    @Test void matchesKnownValuesOfTheGame() {
        assertEquals(0.5632f, InfoFormat.protection(20, 20, 2, 4), 0.001);
        // The same motion gives the well-known 1.25 blocks for a jump of the player.
        assertEquals(1.252, InfoFormat.horseJumpHeight(0.42), 0.001);
    }

    @Test void horseJumpAndMountSpeedArePositiveAndFinite() {
        assertTrue(Double.isFinite(InfoFormat.horseJumpHeight(0.7)));
        assertTrue(InfoFormat.horseJumpHeight(0.7) > 1.0);
        assertTrue(InfoFormat.horseJumpHeight(1.0) > InfoFormat.horseJumpHeight(0.7));
        assertEquals(20.0, InfoFormat.horizontalSpeed(1.0, 0.0, 0.0), 0.001);
    }

    @Test void anglesWrapForNegativeAndLargeYaw() {
        assertEquals(-179.0f, InfoFormat.yaw(-179.0f), 0.001);
        assertEquals(179.0f, InfoFormat.yaw(179.0f), 0.001);
        assertEquals(-1.0f, InfoFormat.yaw(359.0f), 0.001);
    }
}

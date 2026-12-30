package dev.pulse.client.modules.info;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class InfoFormat {
    private InfoFormat() { }

    static int currentDay(long worldTime) {
        long day = Math.floorDiv(worldTime, 24000L) + 1;
        return (int) Math.max(1L, Math.min((long) Integer.MAX_VALUE, day));
    }

    static int chunkCoordinate(int blockCoordinate) { return Math.floorDiv(blockCoordinate, 16); }

    static int chunkPosition(int blockCoordinate) { return Math.floorMod(blockCoordinate, 16); }

    static float yaw(float yaw) { return ((yaw + 180.0f) % 360.0f + 360.0f) % 360.0f - 180.0f; }

    static String angle(float value, int decimals) {
        if (decimals == 0) return String.format(Locale.ROOT, "%.0f", value);
        if (decimals == 1) return String.format(Locale.ROOT, "%.1f", value);
        return String.format(Locale.ROOT, "%.2f", value);
    }

    static int xpBarCap(int level) {
        if (level >= 30) return 112 + (level - 30) * 9;
        if (level >= 15) return 37 + (level - 15) * 5;
        return 7 + level * 2;
    }

    static int xpPointsToNext(int level, float experience, int cap) {
        int points = Math.round((1.0f - Math.max(0.0f, Math.min(1.0f, experience))) * cap);
        return Math.max(0, points);
    }

    /** Share of a hit that armour and Protection absorb, from CombatRules. Protection counts one point per level. */
    static float protection(float damage, float armor, float toughness, int protectionLevels) {
        float effective = Math.max(armor * 0.2f, Math.min(20, armor - damage / (2 + toughness / 4)));
        float left = 1 - effective / 25;
        return 1 - left * (1 - Math.min(20, protectionLevels) / 25f);
    }

    static String realTime(LocalDateTime time, boolean twelveHour, boolean seconds, boolean date) {
        String clock = twelveHour
                ? time.format(DateTimeFormatter.ofPattern(seconds ? "h:mm:ss a" : "h:mm a", Locale.ENGLISH))
                : time.format(DateTimeFormatter.ofPattern(seconds ? "HH:mm:ss" : "HH:mm"));
        if (!date) return clock;
        return clock + " " + time.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    /** From LivingEntity.calculateFallDamage. Jump Boost and enchantments are part of the attributes. */
    static int fallDamage(double fallDistance, double safeDistance, double multiplier) {
        return Math.max(0, (int) Math.floor((fallDistance + 1.0E-6 - safeDistance) * multiplier));
    }

    static double horseJumpHeight(double jumpStrength) {
        double velocity = Math.max(0.0, jumpStrength);
        double height = 0.0;
        double position = 0.0;
        for (int tick = 0; tick < 200 && velocity > 0.0; tick++) {
            position += velocity;
            velocity = (velocity - 0.08) * 0.98;
            if (position > height) height = position;
        }
        return height;
    }

    static double horizontalSpeed(double dx, double dy, double dz) {
        return Math.sqrt(dx * dx + dy * dy + dz * dz) * 20.0;
    }
}

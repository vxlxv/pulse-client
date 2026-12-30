package dev.pulse.client.modules.hud;

import java.util.Locale;

/** Text formatting shared by the HUD modules. */
final class HudFormat {
    private static final String[] POINTS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};

    private HudFormat() { }

    /** Compass bearing (0 = north, clockwise) from a Minecraft yaw (0 = south). */
    static float bearing(float yaw) { return ((yaw + 180) % 360 + 360) % 360; }

    static String compassPoint(float bearing) { return POINTS[Math.round(bearing / 45) % 8]; }

    /** Signed shortest angle from one bearing to another, in -180..180. */
    static float angleBetween(float from, float to) { return ((to - from) % 360 + 540) % 360 - 180; }

    /** h:mm:ss, or m:ss below an hour. */
    static String duration(long millis) {
        long s = Math.max(0, millis) / 1000;
        return s >= 3600 ? String.format(Locale.ROOT, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60) : String.format(Locale.ROOT, "%d:%02d", s / 60, s % 60);
    }

    /** m:ss.t for stopwatches. */
    static String precise(long millis) { return duration(millis) + '.' + Math.max(0, millis) / 100 % 10; }

    /** Clock text for a world time; tick 0 is 06:00. */
    static String worldTime(long ticks, boolean twelveHour) {
        long day = Math.floorMod(ticks + 6000, 24000L);
        return clock((int) (day / 1000), (int) (day % 1000 * 60 / 1000), twelveHour);
    }

    static String clock(int hour, int minute, boolean twelveHour) {
        if (!twelveHour) return String.format(Locale.ROOT, "%02d:%02d", hour, minute);
        return String.format(Locale.ROOT, "%d:%02d %s", (hour + 11) % 12 + 1, minute, hour < 12 ? "AM" : "PM");
    }

    static String roman(int level) {
        String[] numerals = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return level > 0 && level < numerals.length ? numerals[level] : String.valueOf(level);
    }

    static String decimal(double value) { return String.format(Locale.ROOT, "%.1f", value); }
}

package dev.pulse.client.modules.track;

import java.util.Locale;

/** Pure formatting and wrapping helpers used by tracking HUDs. */
final class TrackFormat {
    private TrackFormat() { }

    static float wrapAngle(float angle) { return ((angle % 360) + 360) % 360; }

    static float angleTo(float from, float to) { return ((TrackFormat.wrapAngle(to - from) + 540) % 360) - 180; }

    static String roman(int level) {
        String[] values = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return level >= 1 && level < values.length ? values[level] : String.valueOf(level);
    }

    static String distance(double blocks) {
        if (blocks < 1000) return String.format(Locale.ROOT, "%.0fm", blocks);
        return String.format(Locale.ROOT, "%.2fkm", blocks / 1000.0);
    }

    static String time(long millis) {
        long seconds = Math.max(0, millis) / 1000;
        long hours = seconds / 3600;
        long minutes = seconds / 60 % 60;
        long remaining = seconds % 60;
        return hours > 0 ? String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, remaining)
                : String.format(Locale.ROOT, "%d:%02d", minutes, remaining);
    }
}

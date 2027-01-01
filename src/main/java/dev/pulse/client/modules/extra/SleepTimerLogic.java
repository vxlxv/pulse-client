package dev.pulse.client.modules.extra;

import java.util.Locale;

final class SleepTimerLogic {
    private static final long DAY = 24000L;
    private static final long CLEAR_START = 12542L;
    private static final long CLEAR_END = 23459L;
    private static final long RAIN_START = 12010L;
    private static final long RAIN_END = 23991L;

    private SleepTimerLogic() { }

    static long normalize(long worldTime) { return Math.floorMod(worldTime, DAY); }

    static boolean canSleep(long worldTime, boolean raining, boolean thundering) {
        if (thundering) return true;
        long time = normalize(worldTime);
        long start = raining ? RAIN_START : CLEAR_START;
        long end = raining ? RAIN_END : CLEAR_END;
        return time >= start && time <= end;
    }

    static long ticksUntil(long worldTime, boolean raining, boolean thundering) {
        if (canSleep(worldTime, raining, thundering)) return 0;
        long time = normalize(worldTime);
        long start = raining ? RAIN_START : CLEAR_START;
        long until = start - time;
        return until < 0 ? until + DAY : until;
    }

    static String format(long ticks) {
        if (ticks <= 0) return "Now";
        long seconds = (ticks + 19) / 20;
        return String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
    }

    static boolean stopped(long firstTime, long currentTime, long elapsedMillis) {
        return elapsedMillis >= 5000 && firstTime == currentTime;
    }
}

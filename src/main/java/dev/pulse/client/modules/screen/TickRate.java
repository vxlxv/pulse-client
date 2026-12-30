package dev.pulse.client.modules.screen;

import java.util.List;


/** Measures ticks per second in the last few time updates, which the server sends every 20 ticks. */
final class TickRate {
    private static final int SAMPLES = 6;
    private static final double FULL = 20;

    private final long[] nanos = new long[SAMPLES];
    private final long[] ticks = new long[SAMPLES];
    private int count;

    synchronized void clear() { count = 0; }

    synchronized void update(long worldTime, long now) {
        // Another world, or the time was changed.
        if (count > 0 && (worldTime <= ticks[count - 1] || worldTime - ticks[count - 1] > 200)) count = 0;
        if (count == SAMPLES) {
            System.arraycopy(nanos, 1, nanos, 0, SAMPLES - 1);
            System.arraycopy(ticks, 1, ticks, 0, SAMPLES - 1);
            count--;
        }
        nanos[count] = now;
        ticks[count++] = worldTime;
    }

    /** 0 while there is not enough data. */
    synchronized double get(long now) {
        if (count < 2) return 0;
        double seconds = (nanos[count - 1] - nanos[0]) / 1.0e9;
        double rate = Math.min(FULL, (ticks[count - 1] - ticks[0]) / seconds);
        // An overdue update means that the server is slow right now.
        double waiting = (now - nanos[count - 1]) / 1.0e9;
        return waiting > 2 ? Math.min(rate, FULL / waiting) : rate;
    }
}

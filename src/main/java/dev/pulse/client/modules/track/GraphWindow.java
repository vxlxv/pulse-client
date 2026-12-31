package dev.pulse.client.modules.track;

import java.util.Arrays;

/** A rolling one-second graph window, independent of Minecraft. */
final class GraphWindow {
    private static final int MAX_SECONDS = 30;
    private final double[] values = new double[MAX_SECONDS];
    private final long[] timestamps = new long[MAX_SECONDS];

    GraphWindow() { clear(); }

    void clear() { Arrays.fill(values, 0); Arrays.fill(timestamps, -1); }

    void record(long now, double value) {
        int bucket = (int) ((now / 1000) % MAX_SECONDS);
        values[bucket] = value;
        timestamps[bucket] = now / 1000;
    }

    void add(long now, double value) {
        int bucket = (int) ((now / 1000) % MAX_SECONDS);
        long stamp = now / 1000;
        if (timestamps[bucket] != stamp) {
            values[bucket] = 0;
            timestamps[bucket] = stamp;
        }
        values[bucket] += value;
    }

    double[] shown(long now, int seconds) {
        seconds = Math.max(5, Math.min(MAX_SECONDS, seconds));
        double[] shown = new double[seconds];
        long latest = now / 1000;
        for (int i = 0; i < seconds; i++) {
            long bucket = latest - seconds + i + 1;
            int index = (int) (bucket % MAX_SECONDS);
            shown[i] = timestamps[index] == bucket ? values[index] : 0;
        }
        return shown;
    }

    double highest(long now, int seconds) {
        double highest = 0;
        for (double value : shown(now, seconds)) if (value > highest) highest = value;
        return highest;
    }

    /** The value of this second, or of the one before while this one has none yet. */
    double current(long now) {
        double[] latest = shown(now, 5);
        return timestamps[(int) (now / 1000 % MAX_SECONDS)] == now / 1000 ? latest[4] : latest[3];
    }
}

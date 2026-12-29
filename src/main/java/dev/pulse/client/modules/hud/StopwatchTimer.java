package dev.pulse.client.modules.hud;

import java.util.ArrayList;
import java.util.List;

/** Stopwatch state; all methods take the current time in milliseconds. */
final class StopwatchTimer {
    private long accumulated;
    private long startedAt = -1;
    private final List<Long> laps = new ArrayList<>();

    boolean isRunning() { return startedAt >= 0; }

    void toggle(long now) {
        if (isRunning()) {
            accumulated += now - startedAt;
            startedAt = -1;
        } else {
            startedAt = now;
        }
    }

    long elapsed(long now) { return accumulated + (isRunning() ? now - startedAt : 0); }

    /** Records the time since the previous lap. Ignored while stopped. */
    void lap(long now) {
        if (!isRunning()) return;
        long previous = 0;
        for (long lap : laps) previous += lap;
        laps.add(elapsed(now) - previous);
    }

    List<Long> laps() { return laps; }

    void reset() {
        accumulated = 0;
        startedAt = -1;
        laps.clear();
    }
}

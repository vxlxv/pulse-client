package dev.pulse.client.modules.track;

/** Wall-clock countdown state. Start/pause and frame-independent remaining time. */
final class CountdownTimer {
    private long duration;
    private long remaining;
    private long startedAt = -1;
    private boolean finished;

    void configure(long minutes, long seconds) {
        duration = (minutes * 60 + seconds) * 1000;
        remaining = duration;
        startedAt = -1;
        finished = duration <= 0;
    }

    void press(long now) {
        if (finished) {
            remaining = duration;
            finished = false;
            startedAt = -1;
        } else if (startedAt >= 0) {
            remaining = durationRemaining(now);
            startedAt = -1;
        } else {
            startedAt = now;
        }
    }

    void update(long now) {
        if (startedAt >= 0) {
            if (durationRemaining(now) <= 0) {
                remaining = 0;
                startedAt = -1;
                finished = true;
            }
        }
    }

    private long durationRemaining(long now) {
        return remaining - (now - startedAt);
    }

    long remaining(long now) {
        if (startedAt >= 0) return Math.max(0, durationRemaining(now));
        return remaining;
    }

    boolean isRunning() { return startedAt >= 0; }
    boolean isFinished() { return finished; }
    long duration() { return duration; }
    void reset() { remaining = duration; startedAt = -1; finished = duration <= 0; }
}

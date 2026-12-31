package dev.pulse.client.modules.screen;

/** Counts playing time until a reminder is due. Five minutes away from a world count as a break. */
final class PlayClock {
    private static final long BREAK_MS = 5 * 60_000;
    private static final long LONGEST_GAP_MS = 5_000;

    private long played;
    private long last;
    private long lastPlayed;

    void reset() {
        played = 0;
        last = 0;
        lastPlayed = 0;
    }

    /** Returns true once each time the minutes are full. */
    boolean update(boolean playing, long now, int minutes) {
        long passed = last == 0 ? 0 : Math.max(0, now - last);
        last = now;
        if (!playing) {
            if (lastPlayed != 0 && now - lastPlayed >= BREAK_MS) played = 0;
            return false;
        }
        lastPlayed = now;
        // The computer slept, or its clock was changed.
        if (passed >= BREAK_MS) played = 0;
        else played += Math.min(passed, LONGEST_GAP_MS);
        if (played < minutes * 60_000L) return false;
        played = 0;
        return true;
    }
}

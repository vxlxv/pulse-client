package dev.pulse.client.modules.combat;


/** Counts hits in a row. Being hit, or a pause, ends the combo. */
final class ComboState {
    private int count;
    private int best;
    private long lastHit;

    void hit(long now) {
        count++;
        best = Math.max(best, count);
        lastHit = now;
    }

    void end() { count = 0; }

    int count(long now, long timeout) {
        if (now - lastHit > timeout) count = 0;
        return count;
    }

    int best() { return best; }
}

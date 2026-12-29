package dev.pulse.client.modules.integration;

/** Growing pauses between attempts to reach a service that is not there: 15 s, 30 s, 1 min, ... up to 5 min. */
final class Backoff {
    private static final long FIRST = 15_000;
    private static final long LONGEST = 300_000;
    private long next = FIRST;

    long failed() {
        long wait = next;
        next = Math.min(LONGEST, next * 2);
        return wait;
    }

    void reset() { next = FIRST; }
}

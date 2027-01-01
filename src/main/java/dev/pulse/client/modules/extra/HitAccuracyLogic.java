package dev.pulse.client.modules.extra;

final class HitAccuracyLogic {
    private int clicks;
    private int hits;

    void reset() { clicks = 0; hits = 0; }
    void click() { clicks++; }
    void hit() { if (hits < clicks) hits++; }
    int clicks() { return clicks; }
    int hits() { return hits; }

    static int percent(int hits, int clicks) {
        if (clicks <= 0) return 0;
        return (int) Math.round(Math.min(hits, clicks) * 100.0 / clicks);
    }
}

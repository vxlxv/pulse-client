package dev.pulse.client.modules.track;

/** Counts alive-to-dead transitions once, independent of respawn object replacement. */
final class DeathCounterLogic {
    private boolean alive = true;
    private int deaths;
    private long lastAliveAt;

    void start(long now) {
        alive = true;
        deaths = 0;
        lastAliveAt = now;
    }

    void update(boolean isAlive, long now) {
        if (alive && !isAlive) {
            deaths++;
            alive = false;
        } else if (!alive && isAlive) {
            alive = true;
            lastAliveAt = now;
        }
    }

    int deaths() { return deaths; }

    long survived(long now) { return alive ? Math.max(0, now - lastAliveAt) : 0; }
}

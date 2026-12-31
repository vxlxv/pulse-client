package dev.pulse.client.modules.track;

/** Counts alive-to-dead transitions once, independent of respawn object replacement. */
final class DeathCounterLogic {
    private boolean alive;
    private int deaths;
    private long lastAliveAt;
    private boolean started;

    void clear() {
        alive = false;
        started = false;
        deaths = 0;
    }

    void update(boolean isAlive, long now) {
        // The time starts when the player is first seen alive, not in the main menu.
        if (!started && !isAlive) return;
        started = true;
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

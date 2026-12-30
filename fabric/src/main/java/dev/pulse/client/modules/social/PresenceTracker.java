package dev.pulse.client.modules.social;

import java.util.HashSet;
import java.util.Set;

/** Turns successive snapshots of "friends on this server" into join and leave events. */
final class PresenceTracker {
    private final Set<String> present = new HashSet<>();
    private final Set<String> joined = new HashSet<>();
    private final Set<String> left = new HashSet<>();
    private long quietUntil;

    /** Forgets everyone. Friends found before quietUntil are taken as already there. */
    void reset(long quietUntil) {
        this.quietUntil = quietUntil;
        present.clear();
        joined.clear();
        left.clear();
    }

    void update(Set<String> now, long time) {
        joined.clear();
        left.clear();
        if (time >= quietUntil) {
            joined.addAll(now);
            joined.removeAll(present);
            left.addAll(present);
            left.removeAll(now);
        }
        present.clear();
        present.addAll(now);
    }

    Set<String> joined() { return joined; }
    Set<String> left() { return left; }
}

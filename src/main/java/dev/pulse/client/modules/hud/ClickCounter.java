package dev.pulse.client.modules.hud;

import java.util.ArrayDeque;
import java.util.Deque;

/** Clicks within the last second. */
final class ClickCounter {
    private final Deque<Long> clicks = new ArrayDeque<>();

    void click(long now) { clicks.addLast(now); }

    int count(long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() >= 1000) clicks.removeFirst();
        return clicks.size();
    }

    void clear() { clicks.clear(); }
}

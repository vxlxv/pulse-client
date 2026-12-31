package dev.pulse.client.modules.hud;

import java.util.ArrayDeque;
import java.util.Deque;

/** Clicks within the last second. */
public final class ClickCounter {
    private final Deque<Long> clicks = new ArrayDeque<>();

    public void click(long now) { clicks.addLast(now); }

    public int count(long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() >= 1000) clicks.removeFirst();
        return clicks.size();
    }

    public void clear() { clicks.clear(); }
}

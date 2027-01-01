package dev.pulse.client.modules.extra;

import java.util.ArrayList;
import java.util.List;

final class HealthLogLogic {
    static final class Entry {
        final float change;
        final long at;

        Entry(float change, long at) {
            this.change = change;
            this.at = at;
        }
    }

    private final List<Entry> entries = new ArrayList<>();

    void reset() { entries.clear(); }

    void update(float before, float after, long now, int limit, long retentionMillis) {
        float change = after - before;
        if (Math.abs(change) >= 0.001f) entries.add(0, new Entry(change, now));
        prune(now, limit, retentionMillis);
    }

    void prune(long now, int limit, long retentionMillis) {
        while (entries.size() > Math.max(0, limit)) entries.remove(entries.size() - 1);
        entries.removeIf(entry -> now - entry.at > retentionMillis);
    }

    List<Entry> entries() { return entries; }

    static String format(float change) {
        if (change == 0) return "0";
        String value = String.format(java.util.Locale.ROOT, "%.1f", change);
        if (value.endsWith(".0")) value = value.substring(0, value.length() - 2);
        return change > 0 ? "+" + value : value;
    }
}

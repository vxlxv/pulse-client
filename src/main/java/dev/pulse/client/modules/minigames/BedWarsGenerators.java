package dev.pulse.client.modules.minigames;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Theme;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Counts down BedWars generator tiers and end-game events from sidebar timestamps. */
final class BedWarsGenerators extends HudModule {
    private final GameTracker tracker;

    BedWarsGenerators(GameTracker tracker) {
        super("bedwars_generators", "Generator Timer", "Counts down BedWars diamond and emerald tiers and game events",
                Category.MINIGAMES, "timer", 1, 0, 115, 220);
        this.tracker = tracker;
    }

    @Override protected void onEnable() { tracker.moduleEnabled(); }
    @Override protected void onDisable() { tracker.moduleDisabled(); }
    @Override public boolean hasContent() { return "BEDWARS".equals(tracker.mode()) && !currentEntries().isEmpty(); }
    @Override public float width(boolean preview) { return 70; }
    @Override public float height(boolean preview) { return 6 + ((preview ? 4 : currentEntries().size()) + 1) / 2 * 17; }

    @Override protected void draw(float partialTicks, boolean preview) {
        List<Entry> entries = preview ? previewEntries() : currentEntries();
        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            float x = i % 2 == 0 ? 5 : 37;
            float y = 5 + i / 2 * 17;
            Fonts.MEDIUM.draw(shortLabel(entry.label), x, y, 5.8f, entry.color);
            Fonts.REGULAR.draw(entry.time, x, y + 8, 6, Theme.TEXT_MUTED);
        }
    }

    private List<Entry> currentEntries() {
        List<Entry> entries = new ArrayList<>();
        add(entries, "diamond");
        add(entries, "emerald");
        add(entries, "bed_destruction");
        add(entries, "sudden_death");
        return entries;
    }

    private void add(List<Entry> entries, String key) {
        if (!tracker.hasTimer(key)) return;
        long seconds = tracker.timerSeconds(key);
        entries.add(new Entry(tracker.timerLabel(key), format(seconds), "bed_destruction".equals(key) ? Theme.DANGER : Theme.secondary()));
    }

    private static List<Entry> previewEntries() {
        List<Entry> entries = new ArrayList<>();
        entries.add(new Entry("Diamond II", "01:25", Theme.secondary()));
        entries.add(new Entry("Emerald III", "04:10", Theme.SUCCESS));
        entries.add(new Entry("Bed gone", "04:00", Theme.DANGER));
        entries.add(new Entry("Sudden Death", "08:00", Theme.WARNING));
        return entries;
    }

    private static String format(long seconds) {
        return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
    }

    private static String shortLabel(String label) {
        String lower = label.toLowerCase(Locale.ROOT);
        if (lower.startsWith("diamond ")) return "Dia " + label.substring(label.indexOf(' ') + 1);
        if (lower.startsWith("emerald ")) return "Em " + label.substring(label.indexOf(' ') + 1);
        if (lower.startsWith("sudden")) return "Sudden";
        return Fonts.MEDIUM.trim(label, 5.8f, 28);
    }

    private static final class Entry {
        final String label;
        final String time;
        final int color;

        Entry(String label, String time, int color) {
            this.label = label;
            this.time = time;
            this.color = color;
        }
    }
}

package dev.pulse.client.modules.minigames;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class SkyWarsRefill extends TextHudModule {
    private final GameTracker tracker;

    SkyWarsRefill(GameTracker tracker) {
        super("skywars_refill", "SkyWars Refill Timer", "Counts down SkyWars chest refills from the sidebar", Category.MINIGAMES, "timer", 1, 0, 152.5, 147);
        this.tracker = tracker;
    }

    @Override protected void onEnable() { tracker.moduleEnabled(); }
    @Override protected void onDisable() { tracker.moduleDisabled(); }

    @Override protected List<Line> lines(boolean preview) {
        List<Line> lines = new ArrayList<>();
        if (preview) lines.add(new Line("Chest refill", "01:18"));
        else if ("SKYWARS".equals(tracker.mode()) && tracker.refillAnnounced()) lines.add(new Line("Chest refill", format(tracker.refillSeconds())));
        return lines;
    }

    private static String format(int seconds) {
        return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
    }
}

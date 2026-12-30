package dev.pulse.client.modules.minigames;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.BooleanSetting;

import java.util.ArrayList;
import java.util.List;

final class DuelsWinstreak extends TextHudModule {
    private final GameTracker tracker;
    private final BooleanSetting perMode = add(new BooleanSetting("perMode", "Per duel mode", "Show streaks for the sidebar duel mode", true));

    DuelsWinstreak(GameTracker tracker) {
        super("duels_winstreak", "Duels Winstreak Tracker", "Tracks local Duels winstreaks, optionally per mode", Category.MINIGAMES, "flame", 1, 0, 125, 150);
        this.tracker = tracker;
    }

    @Override protected void onEnable() { tracker.moduleEnabled(); }
    @Override protected void onDisable() { tracker.moduleDisabled(); }

    @Override protected List<Line> lines(boolean preview) {
        List<Line> lines = new ArrayList<>();
        if (preview) {
            lines.add(new Line("Current", "4"));
            lines.add(new Line("Best", "12"));
            if (perMode.on()) lines.add(new Line("Mode", "Classic"));
            return lines;
        }
        if (!"DUELS".equals(tracker.mode())) return lines;
        MinigameStats stats = perMode.on() ? tracker.duelModes().get(tracker.duelMode()) : tracker.stats("DUELS");
        if (stats == null) stats = tracker.stats("DUELS");
        lines.add(new Line("Current", String.valueOf(stats.winstreak)));
        lines.add(new Line("Best", String.valueOf(stats.bestWinstreak)));
        if (perMode.on()) lines.add(new Line("Mode", tracker.duelMode()));
        return lines;
    }
}

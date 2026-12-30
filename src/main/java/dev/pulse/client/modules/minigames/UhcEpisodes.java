package dev.pulse.client.modules.minigames;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.NumberSetting;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class UhcEpisodes extends TextHudModule {
    private final GameTracker tracker;
    private final NumberSetting length = add(new NumberSetting("length", "Episode length", "Minutes per UHC episode", 20, 5, 60, 1, " min"));

    UhcEpisodes(GameTracker tracker) {
        super("uhc_episodes", "UHC Episode Timer", "Shows UHC episode number and time left, started from chat or the keybind", Category.MINIGAMES, "timer", 1, 0, -150, 145);
        this.tracker = tracker;
    }

    @Override protected void onEnable() {
        tracker.moduleEnabled();
        tracker.setEpisodeLength(length.asInt());
    }

    @Override protected void onDisable() { tracker.moduleDisabled(); }
    @Override public float width(boolean preview) { return 100; }
    @Override public void onBindPressed() { tracker.startEpisode(); }

    @Override protected List<Line> lines(boolean preview) {
        List<Line> lines = new ArrayList<>();
        tracker.setEpisodeLength(length.asInt());
        if (preview) {
            lines.add(new Line("Episode", "3"));
            lines.add(new Line("Time left", "12:34"));
        } else if ("UHC".equals(tracker.mode())) {
            lines.add(new Line("Episode", String.valueOf(tracker.episodeNumber())));
            lines.add(new Line("Time left", format(tracker.episodeRemainingMillis())));
        }
        return lines;
    }

    private static String format(long millis) {
        long seconds = millis / 1000;
        return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
    }
}

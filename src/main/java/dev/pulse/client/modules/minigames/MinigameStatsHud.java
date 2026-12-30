package dev.pulse.client.modules.minigames;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

abstract class MinigameStatsHud extends HudModule {
    private final GameTracker tracker;
    private final String statsMode;
    private final ModeSetting scope = add(new ModeSetting("scope", "Scope", "Statistics scope", "All time", "This session"));
    private final BooleanSetting games = add(new BooleanSetting("games", "Games", "", true));
    private final BooleanSetting wins = add(new BooleanSetting("wins", "Wins", "", true));
    private final BooleanSetting losses = add(new BooleanSetting("losses", "Losses", "", false));
    private final BooleanSetting kills = add(new BooleanSetting("kills", "Kills", "", true));
    private final BooleanSetting deaths = add(new BooleanSetting("deaths", "Deaths", "", false));
    private final BooleanSetting finalKills = add(new BooleanSetting("finalKills", "Final kills", "", false));
    private final BooleanSetting finalDeaths = add(new BooleanSetting("finalDeaths", "Final deaths", "", false));
    private final BooleanSetting bedsBroken = add(new BooleanSetting("bedsBroken", "Beds broken", "", false));
    private final BooleanSetting streak = add(new BooleanSetting("winstreak", "Winstreak", "", false));
    private final BooleanSetting kd = add(new BooleanSetting("kd", "K/D", "", true));
    private final BooleanSetting fkdr = add(new BooleanSetting("fkdr", "FKDR", "", false));
    private final BooleanSetting wl = add(new BooleanSetting("wl", "W/L", "", false));
    private final String title;

    MinigameStatsHud(GameTracker tracker, String id, String title, String statsMode, String description, String icon,
            double offsetX, double offsetY) {
        super(id, title, description, Category.MINIGAMES, icon, 1, 0, offsetX, offsetY);
        this.tracker = tracker;
        this.title = title.toUpperCase(Locale.ROOT);
        this.statsMode = statsMode;
    }

    @Override protected void onEnable() { tracker.moduleEnabled(); }
    @Override protected void onDisable() { tracker.moduleDisabled(); }
    @Override public boolean hasContent() { return statsMode.equals(tracker.mode()); }
    @Override public float width(boolean preview) { return 145; }
    @Override public float height(boolean preview) { return 16 + (rows(preview).size() + 1) / 2 * 11; }

    @Override protected void draw(float partialTicks, boolean preview) {
        Fonts.BOLD.draw(title, 6, 4, 7.5f, Theme.TEXT);
        List<Entry> values = rows(preview);
        for (int i = 0; i < values.size(); i++) {
            Entry entry = values.get(i);
            float colX = i % 2 == 0 ? 6 : 76;
            float y = 16 + i / 2 * 11;
            Fonts.REGULAR.draw(entry.label, colX, y, 6.5f, Theme.TEXT_MUTED);
            Fonts.MEDIUM.drawRight(entry.value, colX + 64, y, 6.5f, Theme.TEXT);
        }
    }

    private List<Entry> rows(boolean preview) {
        MinigameStats stats = preview ? sample() : tracker.stats(statsMode, scope.get());
        List<Entry> rows = new ArrayList<>();
        if (games.on()) rows.add(new Entry("Games", String.valueOf(stats.games)));
        if (wins.on()) rows.add(new Entry("Wins", String.valueOf(stats.wins)));
        if (losses.on()) rows.add(new Entry("Losses", String.valueOf(stats.losses)));
        if (kills.on()) rows.add(new Entry("Kills", String.valueOf(stats.kills)));
        if (deaths.on()) rows.add(new Entry("Deaths", String.valueOf(stats.deaths)));
        if (finalKills.on()) rows.add(new Entry("Final kills", String.valueOf(stats.finalKills)));
        if (finalDeaths.on()) rows.add(new Entry("Final deaths", String.valueOf(stats.finalDeaths)));
        if (bedsBroken.on()) rows.add(new Entry("Beds", String.valueOf(stats.bedsBroken)));
        if (streak.on()) rows.add(new Entry("Streak", String.valueOf(stats.winstreak)));
        if (kd.on()) rows.add(new Entry("K/D", ratio(stats.kd())));
        if (fkdr.on()) rows.add(new Entry("FKDR", ratio(stats.fkdr())));
        if (wl.on()) rows.add(new Entry("W/L", ratio(stats.wl())));
        return rows;
    }

    private static String ratio(double value) { return String.format(Locale.ROOT, "%.2f", value); }

    private static MinigameStats sample() {
        MinigameStats stats = new MinigameStats();
        stats.games = 12;
        stats.wins = 7;
        stats.kills = 48;
        stats.deaths = 20;
        stats.finalKills = 9;
        stats.finalDeaths = 4;
        stats.bedsBroken = 16;
        stats.winstreak = 3;
        return stats;
    }

    private static final class Entry {
        final String label;
        final String value;

        Entry(String label, String value) {
            this.label = label;
            this.value = value;
        }
    }
}

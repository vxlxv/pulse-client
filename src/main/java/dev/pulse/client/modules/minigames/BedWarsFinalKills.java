package dev.pulse.client.modules.minigames;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Theme;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class BedWarsFinalKills extends HudModule {
    private final GameTracker tracker;

    BedWarsFinalKills(GameTracker tracker) {
        super("bedwars_final_kills", "Final Kill Counter", "Shows local BedWars final kills for you and each team",
                Category.MINIGAMES, "crosshair", 1, 0, 115, 147);
        this.tracker = tracker;
    }

    @Override protected void onEnable() { tracker.moduleEnabled(); }
    @Override protected void onDisable() { tracker.moduleDisabled(); }
    @Override public boolean hasContent() { return "BEDWARS".equals(tracker.mode()); }
    @Override public float width(boolean preview) { return 70; }
    @Override public float height(boolean preview) { return 17 + (entries(preview).size() + 1) / 2 * 11; }

    @Override protected void draw(float partialTicks, boolean preview) {
        Fonts.BOLD.draw("FINAL KILLS", 5, 3, 6.5f, Theme.TEXT);
        List<Entry> values = entries(preview);
        for (int i = 0; i < values.size(); i++) {
            Entry entry = values.get(i);
            int column = i % 2;
            float x = column == 0 ? 5 : 39;
            float y = 16 + i / 2 * 11;
            Fonts.MEDIUM.draw(Fonts.MEDIUM.trim(entry.name, 6.2f, 27), x, y, 6.2f, entry.color);
            Fonts.MEDIUM.drawRight(String.valueOf(entry.kills), x + 31, y, 6.2f, Theme.TEXT);
        }
    }

    private List<Entry> entries(boolean preview) {
        List<Entry> entries = new ArrayList<>();
        if (preview) {
            entries.add(new Entry("You", 3, Theme.TEXT));
            entries.add(new Entry("Red", 2, MinigameTeams.color("Red")));
            entries.add(new Entry("Blue", 1, MinigameTeams.color("Blue")));
            return entries;
        }
        entries.add(new Entry("You", tracker.ownFinalKills(), Theme.TEXT));
        for (Map.Entry<String, GameTracker.FinalKillTeam> entry : tracker.teamFinalKills().entrySet()) {
            GameTracker.FinalKillTeam team = entry.getValue();
            entries.add(new Entry(team.name, team.kills, team.color));
        }
        return entries;
    }

    private static final class Entry {
        final String name;
        final int kills;
        final int color;

        Entry(String name, int kills, int color) {
            this.name = name;
            this.kills = kills;
            this.color = color;
        }
    }
}

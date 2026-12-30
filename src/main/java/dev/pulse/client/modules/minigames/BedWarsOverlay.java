package dev.pulse.client.modules.minigames;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Theme;

import java.util.Arrays;
import java.util.List;

/** BedWars team state and the player's own BedWars counters. */
final class BedWarsOverlay extends HudModule {
    private final GameTracker tracker;

    BedWarsOverlay(GameTracker tracker) {
        super("bedwars_overlay", "BedWars Overlay", "Shows BedWars team beds and players, with local game counters", Category.MINIGAMES, "bed", 1, 0, -160, 190);
        this.tracker = tracker;
    }

    @Override protected void onEnable() { tracker.moduleEnabled(); }
    @Override protected void onDisable() { tracker.moduleDisabled(); }
    @Override public boolean hasContent() { return "BEDWARS".equals(tracker.mode()); }
    @Override public float width(boolean preview) { return 80; }
    @Override public float height(boolean preview) { return 23 + rows(preview).size() * 12 + 10; }

    @Override protected void draw(float partialTicks, boolean preview) {
        Fonts.BOLD.draw("BED WARS", 6, 5, 8, Theme.TEXT);
        List<String> rows = rows(preview);
        float y = 18;
        for (String row : rows) {
            boolean alive = !row.contains("\u2717") && !row.contains("\u2718");
            boolean bed = row.contains("\u2713");
            int color = MinigameTeams.color(row);
            Fonts.icon(bed ? "bed" : alive ? "user" : "x", 6, y, 9, alive ? color : Theme.DANGER);
            String text = Fonts.MEDIUM.trim(row.replaceAll("[\u2713\u2717\u2718]|YOU$", "").replaceFirst("^[A-Z] ", "").replace(":", "").trim(), 6.5f, 48);
            Fonts.MEDIUM.draw(text, 19, y + 1, 6.5f, Theme.TEXT);
            if (!preview && row.equals(tracker.ownTeam())) Fonts.MEDIUM.drawRight("YOU", 77, y + 1, 5.5f, color);
            y += 12;
        }
        Fonts.REGULAR.draw(preview ? "Kills 4  FK 2  Beds 1" : "Kills " + tracker.ownKills() + "  FK " + tracker.ownFinalKills() + "  Beds " + tracker.ownBeds(),
                6, y + 2, 6.8f, Theme.TEXT_MUTED);
    }

    private List<String> rows(boolean preview) {
        return preview ? Arrays.asList("Red: \u2713", "Blue: 2", "Green: \u2718") : tracker.teamRows();
    }

}

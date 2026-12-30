package dev.pulse.client.modules.minigames;

import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.Ui;

final class StatisticsPage implements MenuPage {
    private final GameTracker tracker;
    private boolean confirmReset;

    StatisticsPage(GameTracker tracker) { this.tracker = tracker; }

    @Override public String title() { return "Statistics"; }
    @Override public String icon() { return "trophy"; }
    @Override public boolean isAvailable() { return tracker.isEnabled(); }

    @Override public void draw(Ui ui, float x, float y, float w, float h) {
        Fonts.BOLD.draw("Minigame statistics", x, y, 13, Theme.TEXT);
        Fonts.REGULAR.draw("Counted locally from the games you play with Pulse", x, y + 18, 7, Theme.TEXT_MUTED);
        card(ui, "BedWars", "BEDWARS", x, y + 38, w / 2 - 4, 118);
        card(ui, "SkyWars", "SKYWARS", x + w / 2 + 4, y + 38, w / 2 - 4, 118);
        card(ui, "UHC", "UHC", x, y + 162, w / 2 - 4, 118);
        card(ui, "Duels", "DUELS", x + w / 2 + 4, y + 162, w / 2 - 4, 118);

        float buttonY = y + h - 26;
        String label = confirmReset ? "Click again to confirm" : "Reset statistics";
        if (ui.button("minigames.reset", label, "rotate-ccw", x + w - 142, buttonY, 142, 22,
                confirmReset ? Ui.Style.DANGER : Ui.Style.SECONDARY)) {
            if (confirmReset) {
                tracker.resetStats();
                confirmReset = false;
            } else {
                confirmReset = true;
            }
        }
    }

    private void card(Ui ui, String title, String mode, float x, float y, float w, float h) {
        MinigameStats stats = tracker.stats(mode);
        Render2D.rounded(x, y, w, h, 8, ui.hovered(x, y, w, h) ? 0xFF1D1D27 : 0xFF15151D);
        Fonts.BOLD.draw(title, x + 10, y + 8, 9, Theme.TEXT);
        String[] lines = {
            "Games " + stats.games,
            "Wins " + stats.wins + "  Losses " + stats.losses,
            "Kills " + stats.kills + "  Deaths " + stats.deaths,
            "Winstreak " + stats.winstreak
        };
        float dy = y + 26;
        for (String line : lines) {
            Fonts.REGULAR.draw(line, x + 10, dy, 7.5f, Theme.TEXT_MUTED);
            dy += 18;
        }
        if ("BEDWARS".equals(mode)) {
            Fonts.REGULAR.draw("FK " + stats.finalKills + "  FKD " + stats.finalDeaths
                    + "  Beds " + stats.bedsBroken, x + 10, dy, 7.5f, Theme.TEXT_MUTED);
        } else if ("DUELS".equals(mode)) {
            Fonts.REGULAR.draw("Modes " + tracker.duelModes().size(), x + 10, dy, 7.5f, Theme.TEXT_MUTED);
        }
    }
}

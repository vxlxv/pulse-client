package dev.pulse.client.modules.integration;

import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.Ui;


final class DiscordPage implements MenuPage {
    private static final String[] STEPS = {
        "Open discord.com/developers/applications and create an application.",
        "Its name appears in Discord after \"Playing\", for example Pulse Client.",
        "Copy the Application ID from its General Information page and paste it below."
    };

    private final DiscordPresence module;

    DiscordPage(DiscordPresence module) { this.module = module; }

    @Override public String title() { return "Discord"; }
    @Override public String icon() { return "radio"; }
    @Override public boolean isAvailable() { return module.isEnabled(); }

    @Override public void draw(Ui ui, float x, float y, float w, float h) {
        Fonts.BOLD.draw("Discord Rich Presence", x, y, 13, Theme.TEXT);
        Fonts.REGULAR.draw("Talks only to the Discord app on this computer. No login and no account data.", x, y + 18, 7, Theme.TEXT_FAINT);
        Render2D.rounded(x, y + 36, w, 28, 7, 0xFF15151D);
        Render2D.circle(x + 13, y + 50, 3, color());
        Fonts.MEDIUM.draw(Fonts.MEDIUM.trim(status(), 8.5f, w - 34), x + 23, y + 44.5f, 8.5f, Theme.TEXT);
        float sy = y + 78;
        for (int i = 0; i < STEPS.length; i++) {
            Fonts.BOLD.draw(i + 1 + ".", x + 2, sy, 8, Theme.PURPLE);
            Fonts.REGULAR.draw(STEPS[i], x + 14, sy, 8, Theme.TEXT_MUTED);
            sy += 15;
        }
        String id = ui.textField("discord.id", module.applicationId.get(), "Application ID", "key-round", 24, x, sy + 5, 200, 21);
        if (!id.equals(module.applicationId.get())) module.applicationId.set(id);
    }

    private int color() {
        DiscordConnection connection = module.connection();
        if (connection == null) return Theme.TEXT_FAINT;
        switch (connection.status()) {
            case CONNECTED: return Theme.SUCCESS;
            case REJECTED: return Theme.DANGER;
            default: return Theme.WARNING;
        }
    }

    private String status() {
        DiscordConnection connection = module.connection();
        if (connection == null) return module.applicationId.get().trim().isEmpty() ? "Not set up yet" : "An application ID has 17 to 20 digits";
        switch (connection.status()) {
            case CONNECTED: return "Connected";
            case CONNECTING: return "Connecting\u2026";
            case REJECTED: return "Discord refused: " + connection.problem();
            default: return "Discord is not running. Pulse keeps looking for it";
        }
    }
}

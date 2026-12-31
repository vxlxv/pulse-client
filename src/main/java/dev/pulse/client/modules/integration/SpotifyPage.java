package dev.pulse.client.modules.integration;

import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.Ui;
import net.minecraft.client.gui.GuiScreen;

final class SpotifyPage implements MenuPage {
    private static final String[] STEPS = {
        "Open developer.spotify.com/dashboard, sign in and create an app.",
        "Choose \"Web API\" and enter this redirect URI exactly:",
        "Copy the app's Client ID and paste it below. The client secret is not needed."
    };

    private final Spotify module;
    private boolean editing;

    SpotifyPage(Spotify module) { this.module = module; }

    @Override public String title() { return "Spotify"; }
    @Override public String icon() { return "music"; }
    @Override public boolean isAvailable() { return module.isEnabled(); }

    @Override public void draw(Ui ui, float x, float y, float w, float h) {
        module.markSeen();
        Fonts.BOLD.draw("Spotify", x, y, 13, Theme.TEXT);
        Fonts.REGULAR.draw("Controls your own Spotify app through its official interface. Controls need Spotify Premium.", x, y + 18, 7, Theme.TEXT_FAINT);
        if (editing || !module.isConfigured()) {
            setup(ui, x, y + 40);
            return;
        }
        if (Privacy.get().hideMusic()) {
            Fonts.MEDIUM.drawCentered("Hidden while Stream Mode hides music", x + w / 2, y + h / 2 - 8, 9, Theme.TEXT_FAINT);
            return;
        }
        SpotifyClient client = module.client();
        switch (client.status()) {
            case SIGNED_OUT:
                message(client.message().isEmpty() ? "Not signed in" : client.message(), x, y, w, h);
                if (centered(ui, "spotify.login", "Sign in with Spotify", x, y, w, h, Ui.Style.PRIMARY)) client.login(module.application());
                if (ui.button("spotify.change", "Use my own Spotify app", null, x + w - 130, y + h - 22, 130, 20, Ui.Style.GHOST)) editing = true;
                return;
            case WAITING_FOR_BROWSER:
                message("Continue in your browser", x, y, w, h);
                if (centered(ui, "spotify.cancel", "Cancel", x, y, w, h, Ui.Style.SECONDARY)) client.cancelLogin();
                if (ui.button("spotify.copy", "Copy link instead", "copy", x + w / 2 - 55, y + h / 2 + 30, 110, 20, Ui.Style.GHOST)) GuiScreen.setClipboardString(client.loginUrl());
                return;
            case CONNECTING:
                message("Connecting\u2026", x, y, w, h);
                break;
            case ERROR:
                message(client.message(), x, y, w, h);
                if (centered(ui, "spotify.retry", "Try again", x, y, w, h, Ui.Style.SECONDARY)) client.retry();
                break;
            case NOTHING_PLAYING:
                message("Nothing is playing. Start a song in Spotify on any device", x, y, w, h);
                if (centered(ui, "spotify.refresh", "Check again", x, y, w, h, Ui.Style.SECONDARY)) client.retry();
                break;
            default:
                player(ui, client, x, y + 44, w);
        }
        footer(ui, client, x, y + h, w);
    }

    private void setup(Ui ui, float x, float y) {
        for (int i = 0; i < STEPS.length; i++) {
            Fonts.BOLD.draw(i + 1 + ".", x + 2, y, 8, Theme.primary());
            Fonts.REGULAR.draw(STEPS[i], x + 14, y, 8, Theme.TEXT_MUTED);
            y += 16;
            if (i != 1) continue;
            Render2D.rounded(x + 14, y, 190, 19, 5, 0xFF15151D);
            Fonts.MEDIUM.draw(SpotifyClient.REDIRECT, x + 21, y + 4.5f, 8, Theme.secondary());
            if (ui.button("spotify.redirect", "Copy", "copy", x + 210, y, 52, 19, Ui.Style.SECONDARY)) GuiScreen.setClipboardString(SpotifyClient.REDIRECT);
            y += 27;
        }
        String id = ui.textField("spotify.id", module.clientId.get(), "Client ID", "key-round", 32, x + 14, y + 4, 248, 21);
        if (!id.equals(module.clientId.get())) module.clientId.set(id);
        if (!module.isConfigured()) Fonts.REGULAR.draw("A client ID has 32 characters, digits and the letters a to f", x + 14, y + 30, 7, Theme.WARNING);
        else if (ui.button("spotify.done", module.usesOwnApp() ? "Done" : "Use Pulse's app", null, x + 14, y + 36, 100, 20, Ui.Style.SECONDARY)) editing = false;
    }

    private static void message(String text, float x, float y, float w, float h) { Fonts.MEDIUM.drawCentered(text, x + w / 2, y + h / 2 - 18, 9, Theme.TEXT_MUTED); }

    private static boolean centered(Ui ui, String id, String label, float x, float y, float w, float h, Ui.Style style) {
        return ui.button(id, label, null, x + w / 2 - 55, y + h / 2 + 4, 110, 22, style);
    }

    private void player(Ui ui, SpotifyClient client, float x, float y, float w) {
        Playback playback = client.playback();
        if (playback == null) return;
        module.drawArt(playback, x, y, 110);
        float tx = x + 126;
        float tw = w - 126;
        Fonts.BOLD.draw(Fonts.BOLD.trim(playback.title, 14, tw), tx, y + 4, 14, Theme.TEXT);
        Fonts.MEDIUM.draw(Fonts.MEDIUM.trim(playback.artist, 9, tw), tx, y + 24, 9, Theme.TEXT_MUTED);
        Fonts.REGULAR.draw(Fonts.REGULAR.trim(playback.album, 8, tw), tx, y + 37, 8, Theme.TEXT_FAINT);

        long progress = playback.progressAt(System.currentTimeMillis());
        float by = y + 62;
        boolean hover = ui.hovered(tx, by - 4, tw, 11);
        Render2D.rounded(tx, by, tw, 3, 1.5f, 0x30FFFFFF);
        if (playback.durationMs > 0) {
            float filled = tw * progress / playback.durationMs;
            Render2D.horizontalGradient(tx, by, Math.max(3, filled), 3, 1.5f, Theme.primary(), Theme.secondary());
            if (hover) Render2D.circle(tx + filled, by + 1.5f, 3.5f, 0xFFFFFFFF);
            if (ui.clicked(tx, by - 4, tw, 11)) client.seek(module.application(), (long) ((ui.mouseX() - tx) / tw * playback.durationMs));
        }
        Fonts.MEDIUM.draw(Spotify.time(progress), tx, by + 7, 6.5f, Theme.TEXT_FAINT);
        Fonts.MEDIUM.drawRight(Spotify.time(playback.durationMs), tx + tw, by + 7, 6.5f, Theme.TEXT_FAINT);

        float cx = tx + tw / 2;
        if (ui.iconButton("spotify.previous", "skip-back", "Previous", cx - 42, y + 85, 22, Theme.TEXT_MUTED)) client.previous(module.application());
        if (ui.iconButton("spotify.play", playback.playing ? "pause" : "play", playback.playing ? "Pause" : "Play", cx - 13, y + 83, 26, Theme.TEXT)) client.playPause(module.application());
        if (ui.iconButton("spotify.next", "skip-forward", "Next", cx + 20, y + 85, 22, Theme.TEXT_MUTED)) client.next(module.application());
        if (!playback.device.isEmpty()) Fonts.REGULAR.draw("Playing on " + Fonts.REGULAR.trim(playback.device, 7, w - 60), x, y + 118, 7, Theme.TEXT_FAINT);
        if (!client.message().isEmpty()) Fonts.MEDIUM.draw(client.message(), x, y + 132, 8, Theme.WARNING);
    }

    private void footer(Ui ui, SpotifyClient client, float x, float bottom, float w) {
        if (ui.button("spotify.logout", "Sign out", "log-out", x + w - 70, bottom - 22, 70, 20, Ui.Style.GHOST)) client.logout();
        String note = client.isPersistent() ? "The sign-in is stored encrypted for your Windows account." : "This system offers no secure storage, so you stay signed in only until the game closes.";
        Fonts.REGULAR.draw(note, x, bottom - 15, 7, Theme.TEXT_FAINT);
    }
}

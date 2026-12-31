package dev.pulse.client.modules.integration;

import dev.pulse.client.PulseClient;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.Setting;
import dev.pulse.client.setting.TextSetting;
import net.minecraft.client.renderer.texture.AbstractTexture;

/** Shows and controls the user's own Spotify app. No audio passes through the game. */
public final class Spotify extends HudModule {
    private static final float WIDTH = 158;
    private static final float HEIGHT = 40;
    private static final long SEEN_FOR = 3000;
    /** Pulse's own Spotify app. Client ids are public; the login works without a secret (PKCE). */
    private static final String PULSE_APP = "30b92cc8af004591bdbb2aa93b8a463d";

    final TextSetting clientId = add(new TextSetting("clientId", "Client ID", "Leave empty to use Pulse's own Spotify app", "", 32));
    private final BooleanSetting showArt = add(new BooleanSetting("showArt", "Album art", "", true));
    private final BooleanSetting hidePaused = add(new BooleanSetting("hidePaused", "Hide while paused", "", false));

    private final AlbumArt art = new AlbumArt();
    private SpotifyClient client;
    private volatile long lastSeen;

    public Spotify() {
        super("spotify", "Spotify", "Shows what you are listening to and controls playback", Category.INTEGRATIONS, "music", 0, 0, 4, 144);
    }

    boolean isConfigured() { return SpotifyClient.isValidId(application()); }
    boolean usesOwnApp() { return !clientId.get().trim().isEmpty(); }
    String application() { return usesOwnApp() ? clientId.get().trim() : PULSE_APP; }
    AlbumArt art() { return art; }

    SpotifyClient client() {
        if (client == null) {
            TokenStore store = new TokenStore(PulseClient.config().root().resolve("spotify.token"));
            client = new SpotifyClient(new SpotifyApi("https://accounts.spotify.com", "https://api.spotify.com", store));
        }
        return client;
    }

    /** Polling continues only while something shows the player. */
    void markSeen() { lastSeen = System.currentTimeMillis(); }

    @Override protected void onEnable() { client().start(); }

    @Override protected void onDisable() {
        client().stop();
        art.clear();
    }

    @Override protected void onSettingChanged(Setting<?> setting) {
        // A sign-in belongs to the application it was made with.
        if (setting == clientId && isEnabled() && client().status() != SpotifyClient.Status.CONNECTING) client().logout();
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        long now = System.currentTimeMillis();
        if (event.phase == TickEvent.Phase.END && isConfigured() && now - lastSeen < SEEN_FOR) client().poll(application(), now);
    }

    @Override public boolean hasContent() {
        if (!isConfigured() || Privacy.get().hideMusic()) return false;
        markSeen();
        Playback playback = client().playback();
        return playback != null && (playback.playing || !hidePaused.on());
    }

    @Override public float width(boolean preview) { return showArt.on() ? WIDTH : WIDTH - 34; }
    @Override public float height(boolean preview) { return HEIGHT; }

    @Override protected void draw(float partialTicks, boolean preview) {
        Playback playback = client().playback();
        if (playback == null && !preview) return;
        String title = playback == null ? "Song title" : playback.title;
        String artist = playback == null ? "Artist" : playback.artist;
        long duration = playback == null ? 210_000 : playback.durationMs;
        long progress = playback == null ? 84_000 : playback.progressAt(System.currentTimeMillis());
        float x = 6;
        if (showArt.on()) {
            drawArt(playback, 5, 5, 30);
            x = 41;
        }
        float w = width(preview) - x - 7;
        Fonts.BOLD.draw(Fonts.BOLD.trim(title, 8, w), x, 5, 8, textColor.argb());
        Fonts.REGULAR.draw(Fonts.REGULAR.trim(artist, 7, w), x, 15.5f, 7, Theme.TEXT_MUTED);
        Render2D.rounded(x, 27, w, 2, 1, 0x40FFFFFF);
        if (duration > 0) Render2D.horizontalGradient(x, 27, Math.max(2, w * progress / duration), 2, 1, Theme.primary(), Theme.secondary());
        Fonts.MEDIUM.draw(time(progress), x, 30.5f, 5.5f, Theme.TEXT_FAINT);
        Fonts.MEDIUM.drawRight(time(duration), x + w, 30.5f, 5.5f, Theme.TEXT_FAINT);
    }

    void drawArt(Playback playback, float x, float y, float size) {
        AbstractTexture texture = playback == null ? null : art.texture(playback.artUrl);
        if (texture != null) {
            Render2D.image(texture, x, y, size, size, 1);
            return;
        }
        Render2D.horizontalGradient(x, y, size, size, 4, Colors.withAlpha(Theme.primary(), 0x70), Colors.withAlpha(Theme.secondary(), 0x70));
        Fonts.icon("music", x + size * 0.28f, y + size * 0.28f, size * 0.44f, Theme.TEXT);
    }

    static String time(long ms) { return ms / 60_000 + ":" + String.format("%02d", ms / 1000 % 60); }
}

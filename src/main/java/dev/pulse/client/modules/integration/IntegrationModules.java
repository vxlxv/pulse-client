package dev.pulse.client.modules.integration;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.ModuleManager;

/** Optional connections to other apps. Both modules are off until the player enables and configures them. */
public final class IntegrationModules {
    private IntegrationModules() { }

    public static void register(ModuleManager modules) {
        Spotify spotify = new Spotify();
        DiscordPresence discord = new DiscordPresence();
        modules.register(spotify);
        modules.register(discord);
        PulseClient.pages().add(new SpotifyPage(spotify));
        PulseClient.pages().add(new DiscordPage(discord));
    }
}

package dev.pulse.client.modules.hosting;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** What the server of this Minecraft version needs. Everything else about hosting is the same in both clients. */
final class HostGame {
    static final class Download {
        final String name;
        final String url;
        final String sha1;
        final long size;

        Download(String name, String url, String sha1, long size) {
            this.name = name;
            this.url = url;
            this.sha1 = sha1;
            this.size = size;
        }
    }

    static final String VERSION = "1.21.11";
    static final Download[] DOWNLOADS = {
        new Download("server.jar", "https://piston-data.mojang.com/v1/objects/64bb6d763bed0a9f1d632ec347938594144943ed/server.jar", "64bb6d763bed0a9f1d632ec347938594144943ed", 56327581)
    };
    static final String MAIN = "net.minecraft.bundler.Main";
    static final List<String> JVM = Collections.emptyList();

    private HostGame() { }

    static Map<String, String> properties(HostSettings settings) {
        Map<String, String> values = new HashMap<>();
        values.put("gamemode", settings.gameMode.get().toLowerCase(Locale.ROOT));
        values.put("difficulty", settings.difficulty.get().toLowerCase(Locale.ROOT));
        // Also removes players who are online when the list changes.
        values.put("enforce-whitelist", "true");
        return values;
    }

    static String playerName() { return Minecraft.getInstance().getUser().getName(); }

    static UUID playerId() { return Minecraft.getInstance().getUser().getProfileId(); }

    static void copy(String text) { Minecraft.getInstance().keyboardHandler.setClipboard(text); }

    static void join(int port) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) mc.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
        String address = "localhost:" + port;
        ConnectScreen.startConnecting(new TitleScreen(), mc, ServerAddress.parseString(address), new ServerData("My server", address, ServerData.Type.OTHER), false, (TransferState) null);
    }
}

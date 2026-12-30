package dev.pulse.client.modules.hosting;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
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

    static final String VERSION = "1.8.9";
    static final Download[] DOWNLOADS = {
        new Download("server.jar", "https://launcher.mojang.com/v1/objects/b58b2ceb36e01bcd8dbf49c8fb66c55a9f0676cd/server.jar", "b58b2ceb36e01bcd8dbf49c8fb66c55a9f0676cd", 8320755),
        // Mojang's own protection for this version against the Log4Shell hole, which a chat message could otherwise use.
        new Download("log4j2.xml", "https://launcher.mojang.com/v1/objects/4bb89a97a66f350bc9f73b3ca8509632682aea2e/log4j2_17-111.xml", "4bb89a97a66f350bc9f73b3ca8509632682aea2e", 1219)
    };
    static final String MAIN = "net.minecraft.server.MinecraftServer";
    static final List<String> JVM = Collections.singletonList("-Dlog4j.configurationFile=log4j2.xml");

    private HostGame() { }

    /** This version writes game mode and difficulty as numbers. */
    static Map<String, String> properties(HostSettings settings) {
        Map<String, String> values = new HashMap<>();
        values.put("gamemode", String.valueOf(Arrays.asList("Survival", "Creative", "Adventure").indexOf(settings.gameMode.get())));
        values.put("difficulty", String.valueOf(Arrays.asList("Peaceful", "Easy", "Normal", "Hard").indexOf(settings.difficulty.get())));
        return values;
    }

    static String playerName() { return Minecraft.getMinecraft().getSession().getUsername(); }

    static UUID playerId() { return Minecraft.getMinecraft().getSession().getProfile().getId(); }

    static void copy(String text) { GuiScreen.setClipboardString(text); }

    static void join(int port) {
        Minecraft mc = Minecraft.getMinecraft();
        // A single-player world is closed by GuiConnecting. Logging out first can make its server stop too early, and the game would wait for it forever.
        if (mc.theWorld != null && !mc.isIntegratedServerRunning()) mc.theWorld.sendQuittingDisconnectingPacket();
        mc.displayGuiScreen(new GuiConnecting(new GuiMainMenu(), mc, new ServerData("My server", "localhost:" + port, false)));
    }
}

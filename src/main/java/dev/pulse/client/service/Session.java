package dev.pulse.client.service;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

/** Where the player currently is. */
public final class Session {
    private final long clientStart = System.currentTimeMillis();
    private long joinedAt;
    private String server;
    private boolean inWorld;

    /** Returns true when the location changed since the last call. */
    public boolean update() {
        Minecraft mc = Minecraft.getMinecraft();
        boolean nowInWorld = mc.theWorld != null && mc.thePlayer != null;
        ServerData data = mc.getCurrentServerData();
        String nowServer = nowInWorld && !mc.isSingleplayer() && data != null ? data.serverIP : null;
        // During a dimension change the world is briefly null while the connection stays open.
        if (!nowInWorld && inWorld && mc.getNetHandler() != null && mc.getNetHandler().getNetworkManager().isChannelOpen()) return false;
        boolean changed = nowInWorld != inWorld || !java.util.Objects.equals(server, nowServer);
        if (changed) joinedAt = System.currentTimeMillis();
        inWorld = nowInWorld;
        server = nowServer;
        return changed;
    }

    public boolean inWorld() { return inWorld; }
    public boolean isMultiplayer() { return inWorld && !Minecraft.getMinecraft().isSingleplayer(); }
    /** Address of the current server, or null in singleplayer, on Realms/LAN without an address, and in menus. */
    public String server() { return server; }
    public long joinedAt() { return joinedAt; }
    public long clientStart() { return clientStart; }
}

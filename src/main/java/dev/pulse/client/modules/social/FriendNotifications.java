package dev.pulse.client.modules.social;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.HashSet;
import java.util.Set;

public final class FriendNotifications extends Module {
    /** The tab list fills up gradually after joining a server. */
    private static final long SETTLE_MS = 5000;

    private final BooleanSetting joins = add(new BooleanSetting("joins", "Joins", "Notify when a friend appears", true));
    private final BooleanSetting leaves = add(new BooleanSetting("leaves", "Leaves", "Notify when a friend disappears", true));
    private final BooleanSetting favoritesOnly = add(new BooleanSetting("favoritesOnly", "Favorites only", "Ignore friends you have not starred", false));

    private final PresenceTracker tracker = new PresenceTracker();
    private NetHandlerPlayClient connection;
    private int ticks;

    public FriendNotifications() {
        super("friend_notifications", "Friend Join Notifications", "Tells you when a friend joins or leaves the server you are on", Category.SOCIAL, "bell");
    }

    @Override public boolean enabledByDefault() { return true; }
    @Override protected void onEnable() { connection = null; }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.isSingleplayer() || ticks++ % 20 != 0) return;
        long now = System.currentTimeMillis();
        if (mc.thePlayer.sendQueue != connection) {
            connection = mc.thePlayer.sendQueue;
            tracker.reset(now + SETTLE_MS);
        }
        Set<String> present = new HashSet<>();
        for (Friend friend : SocialModules.friends().all()) {
            if ((friend.favorite || !favoritesOnly.on()) && connection.getPlayerInfo(friend.name) != null) present.add(friend.name);
        }
        tracker.update(present, now);
        if (joins.on()) for (String name : tracker.joined()) announce(name, "joined this server");
        if (leaves.on()) for (String name : tracker.left()) announce(name, "left this server");
    }

    private void announce(String name, String what) { PulseClient.notifications().info("users", Privacy.get().playerName(name), what); }
}

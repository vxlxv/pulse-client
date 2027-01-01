package dev.pulse.client.modules.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Sounds;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.sounds.SoundEvents;

public final class PingAlert extends Module {
    private static final int PATIENCE = 60;

    private final NumberSetting limit = add(new NumberSetting("limit", "Warn above", "", 250, 50, 1000, 10, " ms"));
    private final BooleanSetting sound = add(new BooleanSetting("sound", "Sound", "", false));

    private final Alarm alarm = new Alarm();
    private int high;

    public PingAlert() {
        super("ping_alert", "Ping Alert", "Warns when the connection to the server stays slow for three seconds", Category.UTILITY, "wifi");
    }

    @Override protected void onDisable() { high = 0; }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        int ping = ping();
        high = ping > limit.get() ? high + 1 : 0;
        if (!alarm.update(high >= PATIENCE)) return;
        PulseClient.notifications().info("wifi", "Slow connection", "Your ping is " + ping + " ms");
        if (sound.on()) Sounds.play(SoundEvents.NOTE_BLOCK_BASS.value(), 0.8f, 0.7f);
    }

    /** As the server reports it; 0 in single player. */
    private static int ping() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.isLocalServer()) return 0;
        PlayerInfo info = mc.player.connection.getPlayerInfo(mc.player.getUUID());
        return info == null ? 0 : info.getLatency();
    }
}

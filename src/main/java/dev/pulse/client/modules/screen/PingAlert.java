package dev.pulse.client.modules.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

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
        if (sound.on()) Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("note.bass"), 0.7f));
    }

    /** As the server reports it; 0 in single player. */
    private static int ping() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.isSingleplayer()) return 0;
        NetworkPlayerInfo info = mc.thePlayer.sendQueue.getPlayerInfo(mc.thePlayer.getUniqueID());
        return info == null ? 0 : info.getResponseTime();
    }
}

package dev.pulse.client.modules.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class NightAlert extends Module {
    private static final int DUSK = 12542;
    private static final int DAWN = 23460;

    private final BooleanSetting dusk = add(new BooleanSetting("dusk", "At nightfall", "", true));
    private final BooleanSetting dawn = add(new BooleanSetting("dawn", "At sunrise", "", true));
    private final BooleanSetting sound = add(new BooleanSetting("sound", "Sound", "", true));

    private Object world;
    private long before;

    public NightAlert() {
        super("night_alert", "Night Alert", "Tells you when night falls and when it ends", Category.PLAYER, "moon");
    }

    /** Whether this time of day was passed. Jumps, for example after sleeping, do not count. */
    static boolean passed(long before, long now, int time) {
        long steps = now - before;
        long start = Math.floorMod(before, 24000L);
        return steps > 0 && steps <= 100 && start < time && start + steps >= time;
    }

    @Override protected void onEnable() { world = null; }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.theWorld == null) return;
        long now = mc.theWorld.getWorldTime();
        boolean overworld = mc.theWorld.provider.getDimensionId() == 0;
        long last = world == mc.theWorld ? before : now;
        world = mc.theWorld;
        before = now;
        if (!overworld) return;
        boolean night = dusk.on() && passed(last, now, DUSK);
        if (!night && !(dawn.on() && passed(last, now, DAWN))) return;
        PulseClient.notifications().info(night ? "moon" : "sun", night ? "Night falls" : "The sun rises", night ? "You can sleep now" : "");
        if (sound.on()) mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("note.harp"), night ? 0.7f : 1.2f));
    }
}

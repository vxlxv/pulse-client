package dev.pulse.client.modules.scene;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.modules.visual.Sparks;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class LevelEffect extends Module {
    private final ModeSetting style = add(new ModeSetting("style", "Style", "", "Magic", "Sparks", "Notes", "Hearts", "Flames", "Snow", "Smoke"));
    private final NumberSetting every = add(new NumberSetting("every", "Every", "", 1, 1, 30, 1, " levels"));
    private final BooleanSetting toast = add(new BooleanSetting("toast", "Notification", "", true));

    private Object world;
    private int level;

    public LevelEffect() {
        super("level_effect", "Level Effect", "Celebrates a new experience level with particles. Only you can see them", Category.VISUAL, "party-popper");
    }

    /** Whether a multiple of the step was reached on the way up. */
    static boolean reached(int before, int now, int step) { return now > before && now / step > before / step; }

    @Override protected void onEnable() { world = null; }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null) return;
        int before = level;
        level = mc.thePlayer.experienceLevel;
        int age = mc.thePlayer.ticksExisted;
        // The level arrives shortly after joining or respawning; that is no progress.
        if (world != mc.theWorld || age < 40) {
            world = mc.theWorld;
            return;
        }
        if (!reached(before, level, every.asInt())) return;
        for (int i = 0; i < 40; i++) {
            double angle = Math.PI * 2 * i / 20;
            Sparks.spawn(style.get(), mc.thePlayer.posX + Math.cos(angle) * 0.8, mc.thePlayer.posY + i * 0.05, mc.thePlayer.posZ + Math.sin(angle) * 0.8, 0, 0.05, 0);
        }
        if (toast.on()) PulseClient.notifications().success("Level " + level, "");
    }
}

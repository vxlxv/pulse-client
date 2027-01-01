package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.modules.visual.Sparks;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Random;

public final class AmbientParticles extends Module {
    private final ModeSetting style = add(new ModeSetting("style", "Style", "", "Sparks", "Snow", "Magic", "Notes", "Hearts", "Flames", "Smoke"));
    private final NumberSetting amount = add(new NumberSetting("amount", "Amount", "", 2, 1, 10, 1, " per tick"));
    private final NumberSetting radius = add(new NumberSetting("radius", "Distance", "", 10, 4, 20, 1, " blocks"));

    private final Random random = new Random();

    public AmbientParticles() {
        super("ambient_particles", "Ambient Particles", "Fills the air around you with slow particles. Only you can see them", Category.VISUAL, "sparkles");
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.isGamePaused()) return;
        for (int i = 0; i < amount.asInt(); i++) {
            Sparks.spawn(style.get(), mc.thePlayer.posX + spread() * radius.get(), mc.thePlayer.posY + 2 + spread() * 3, mc.thePlayer.posZ + spread() * radius.get(), spread() * 0.03, spread() * 0.03, spread() * 0.03);
        }
    }

    private double spread() { return random.nextDouble() * 2 - 1; }
}

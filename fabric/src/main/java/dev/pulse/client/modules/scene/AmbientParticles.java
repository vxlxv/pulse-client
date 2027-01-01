package dev.pulse.client.modules.scene;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.modules.visual.Sparks;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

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
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.player == null || mc.isPaused()) return;
        for (int i = 0; i < amount.asInt(); i++) {
            Sparks.spawn(style.get(), mc.player.getX() + spread() * radius.get(), mc.player.getY() + 2 + spread() * 3, mc.player.getZ() + spread() * radius.get(), spread() * 0.03, spread() * 0.03, spread() * 0.03);
        }
    }

    private double spread() { return random.nextDouble() * 2 - 1; }
}

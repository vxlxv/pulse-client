package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.modules.visual.Sparks;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class ParticleAura extends Module {
    private final ModeSetting shape = add(new ModeSetting("shape", "Shape", "", "Ring", "Spiral", "Crown"));
    private final ModeSetting style = add(new ModeSetting("style", "Style", "", Sparks.STYLES));
    private final NumberSetting speed = add(new NumberSetting("speed", "Speed", "", 1, 0.2, 3, 0.1, "x"));
    private final BooleanSetting firstPerson = add(new BooleanSetting("firstPerson", "Also in first person", "", false));

    private double turn;

    public ParticleAura() {
        super("particle_aura", "Particle Aura", "Particles that circle around you. Only you can see them", Category.VISUAL, "orbit");
    }

    /** Position beside the player at a point of the turn, counted in full turns: x, height, z. */
    static double[] point(String shape, double turn) {
        double angle = turn * Math.PI * 2;
        double radius = "Crown".equals(shape) ? 0.4 : 0.8;
        double wave = Math.abs((turn / 3 % 1 + 1) % 1 * 2 - 1);
        double height = "Crown".equals(shape) ? 2.1 : "Spiral".equals(shape) ? 0.1 + 1.9 * wave : 0.1;
        return new double[] {Math.cos(angle) * radius, height, Math.sin(angle) * radius};
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.isGamePaused() || !firstPerson.on() && mc.gameSettings.thirdPersonView == 0) return;
        turn += 0.05 * speed.get();
        for (int arm = 0; arm < 2; arm++) {
            double[] point = point(shape.get(), turn + arm * 0.5);
            Sparks.spawn(style.get(), mc.thePlayer.posX + point[0], mc.thePlayer.posY + point[1], mc.thePlayer.posZ + point[2], 0, 0, 0);
        }
    }
}

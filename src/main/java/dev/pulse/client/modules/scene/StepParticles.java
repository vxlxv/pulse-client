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

import java.util.Random;

public final class StepParticles extends Module {
    private final ModeSetting style = add(new ModeSetting("style", "Style", "", Sparks.STYLES));
    private final NumberSetting amount = add(new NumberSetting("amount", "Amount", "", 1, 1, 4, 1, "x"));
    private final BooleanSetting firstPerson = add(new BooleanSetting("firstPerson", "Also in first person", "", true));

    private final Random random = new Random();

    public StepParticles() {
        super("step_particles", "Step Particles", "Leaves particles behind you while you move. Only you can see them", Category.VISUAL, "footprints");
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.isGamePaused() || !firstPerson.on() && mc.gameSettings.thirdPersonView == 0) return;
        double dx = mc.thePlayer.posX - mc.thePlayer.prevPosX;
        double dz = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
        if (dx * dx + dz * dz < 0.0025 || mc.thePlayer.isSneaking()) return;
        for (int i = 0; i < amount.asInt(); i++) {
            Sparks.spawn(style.get(), mc.thePlayer.posX - dx * 2 + spread(), mc.thePlayer.posY + 0.1 + random.nextDouble() * 0.2, mc.thePlayer.posZ - dz * 2 + spread(), 0, 0.01, 0);
        }
    }

    private double spread() { return (random.nextDouble() - 0.5) * 0.5; }
}

package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.particle.EntityCrit2FX;
import net.minecraft.client.particle.EntityCritFX;
import net.minecraft.client.particle.EntityDiggingFX;
import net.minecraft.client.particle.EntityExplodeFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.EntityFirework;
import net.minecraft.client.particle.EntityHugeExplodeFX;
import net.minecraft.client.particle.EntityLargeExplodeFX;
import net.minecraft.client.particle.EntityPickupFX;
import net.minecraft.client.particle.EntitySpellParticleFX;

public final class ParticleControl extends Module {
    private static ParticleControl instance;

    private final NumberSetting density = add(new NumberSetting("density", "Density", "Share of particles that is shown", 100, 0, 100, 5, "%"));
    private final BooleanSetting crits = add(new BooleanSetting("crits", "Critical hits", "Including enchanted hits", true));
    private final BooleanSetting potions = add(new BooleanSetting("potions", "Potion effects", "", true));
    private final BooleanSetting blocks = add(new BooleanSetting("blocks", "Block breaking", "", true));
    private final BooleanSetting explosions = add(new BooleanSetting("explosions", "Explosions and fireworks", "", true));
    private final BooleanSetting others = add(new BooleanSetting("others", "Everything else", "", true));

    private final DensityGate gate = new DensityGate();

    public ParticleControl() {
        super("particles", "Particles", "Reduces particles, or hides some kinds completely", Category.VISUAL, "sparkles");
        instance = this;
    }

    public static boolean allows(EntityFX particle) {
        // The pickup animation of items is technically a particle too.
        if (instance == null || !instance.isEnabled() || particle instanceof EntityPickupFX) return true;
        return instance.shows(particle) && instance.gate.pass(instance.density.asInt());
    }

    private boolean shows(EntityFX particle) {
        if (particle instanceof EntityCrit2FX || particle instanceof EntityCritFX) return crits.on();
        if (particle instanceof EntitySpellParticleFX) return potions.on();
        if (particle instanceof EntityDiggingFX) return blocks.on();
        if (particle instanceof EntityExplodeFX || particle instanceof EntityLargeExplodeFX || particle instanceof EntityHugeExplodeFX
                || particle instanceof EntityFirework.SparkFX || particle instanceof EntityFirework.OverlayFX) {
            return explosions.on();
        }
        return others.on();
    }
}

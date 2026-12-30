package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.particle.CritParticle;
import net.minecraft.client.particle.ExplodeParticle;
import net.minecraft.client.particle.FireworkParticles;
import net.minecraft.client.particle.HugeExplosionParticle;
import net.minecraft.client.particle.HugeExplosionSeedParticle;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.client.particle.TerrainParticle;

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

    public static boolean allows(Particle particle) {
        // The pickup animation of items is technically a particle too.
        if (instance == null || !instance.isEnabled() || particle instanceof ItemPickupParticle) return true;
        return instance.shows(particle) && instance.gate.pass(instance.density.asInt());
    }

    private boolean shows(Particle particle) {
        if (particle instanceof CritParticle) return crits.on();
        if (particle instanceof SpellParticle) return potions.on();
        if (particle instanceof TerrainParticle) return blocks.on();
        if (particle instanceof ExplodeParticle || particle instanceof HugeExplosionParticle || particle instanceof HugeExplosionSeedParticle
                || particle.getClass().getName().startsWith(FireworkParticles.class.getName())) {
            return explosions.on();
        }
        return others.on();
    }
}

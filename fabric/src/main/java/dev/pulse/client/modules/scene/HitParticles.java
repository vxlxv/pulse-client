package dev.pulse.client.modules.scene;

import dev.pulse.client.event.AttackEntityEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public final class HitParticles extends Module {
    private final ModeSetting style = add(new ModeSetting("style", "Style", "", "Critical", "Magic", "Blood", "Hearts"));
    private final NumberSetting amount = add(new NumberSetting("amount", "Amount", "", 1, 1, 5, 1, "x"));

    public HitParticles() {
        super("hit_particles", "Hit Particles", "Adds particles of your choice to everything you attack. Damage is not changed", Category.COMBAT, "sparkles");
    }

    @SubscribeEvent public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(event.target instanceof LivingEntity) || !event.target.isAlive()) return;
        for (int i = 0; i < amount.asInt(); i++) {
            if (style.is("Critical")) mc.particleEngine.createTrackingEmitter(event.target, ParticleTypes.CRIT);
            else if (style.is("Magic")) mc.particleEngine.createTrackingEmitter(event.target, ParticleTypes.ENCHANTED_HIT);
            else scatter(mc.level, event.target);
        }
    }

    private void scatter(Level world, Entity target) {
        RandomSource random = world.getRandom();
        boolean blood = style.is("Blood");
        for (int i = 0; i < (blood ? 12 : 3); i++) {
            double x = target.getX() + (random.nextDouble() - 0.5) * target.getBbWidth();
            double y = target.getY() + target.getBbHeight() * (blood ? random.nextDouble() : 1);
            double z = target.getZ() + (random.nextDouble() - 0.5) * target.getBbWidth();
            if (blood) world.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()), x, y, z, 0, 0.1, 0);
            else world.addParticle(ParticleTypes.HEART, x, y, z, 0, 0.1, 0);
        }
    }
}

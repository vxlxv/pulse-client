package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Random;

public final class HitParticles extends Module {
    private final ModeSetting style = add(new ModeSetting("style", "Style", "", "Critical", "Magic", "Blood", "Hearts"));
    private final NumberSetting amount = add(new NumberSetting("amount", "Amount", "", 1, 1, 5, 1, "x"));

    public HitParticles() {
        super("hit_particles", "Hit Particles", "Adds particles of your choice to everything you attack. Damage is not changed", Category.COMBAT, "sparkles");
    }

    @SubscribeEvent public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.entityPlayer != mc.thePlayer || !(event.target instanceof EntityLivingBase) || !event.target.isEntityAlive()) return;
        for (int i = 0; i < amount.asInt(); i++) {
            if (style.is("Critical")) mc.effectRenderer.emitParticleAtEntity(event.target, EnumParticleTypes.CRIT);
            else if (style.is("Magic")) mc.effectRenderer.emitParticleAtEntity(event.target, EnumParticleTypes.CRIT_MAGIC);
            else scatter(mc.theWorld, event.target);
        }
    }

    private void scatter(World world, Entity target) {
        Random random = world.rand;
        boolean blood = style.is("Blood");
        for (int i = 0; i < (blood ? 12 : 3); i++) {
            double x = target.posX + (random.nextDouble() - 0.5) * target.width;
            double y = target.posY + target.height * (blood ? random.nextDouble() : 1);
            double z = target.posZ + (random.nextDouble() - 0.5) * target.width;
            if (blood) world.spawnParticle(EnumParticleTypes.BLOCK_CRACK, x, y, z, 0, 0.1, 0, Block.getStateId(Blocks.redstone_block.getDefaultState()));
            else world.spawnParticle(EnumParticleTypes.HEART, x, y, z, 0, 0.1, 0);
        }
    }
}

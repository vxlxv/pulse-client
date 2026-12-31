package dev.pulse.client.modules.combat;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.modules.visual.Sparks;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Random;

public final class KillEffect extends Module implements HitTracker.Listener {
    private static final int PATIENCE = 20;

    private final ModeSetting style = add(new ModeSetting("style", "Style", "", Sparks.STYLES));
    private final NumberSetting amount = add(new NumberSetting("amount", "Amount", "", 40, 10, 100, 10));
    private final BooleanSetting sound = add(new BooleanSetting("sound", "Sound", "", true));

    private final Random random = new Random();
    private Entity target;
    private int left;

    public KillEffect() {
        super("kill_effect", "Kill Effect", "A burst of particles where something you hit was defeated. Only you can see it", Category.COMBAT, "swords");
    }

    @Override protected void onDisable() { target = null; }

    @Override public void onHit(Entity hit) {
        target = hit;
        left = PATIENCE;
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || target == null) return;
        if (target instanceof EntityLivingBase && ((EntityLivingBase) target).getHealth() <= 0) burst();
        else if (--left <= 0) target = null;
    }

    private void burst() {
        for (int i = 0; i < amount.asInt(); i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 0.05 + random.nextDouble() * 0.15;
            double height = target.height * random.nextDouble();
            Sparks.spawn(style.get(), target.posX, target.posY + height, target.posZ, Math.cos(angle) * speed, 0.05 + random.nextDouble() * 0.15, Math.sin(angle) * speed);
        }
        if (sound.on()) Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("random.levelup"), 1.6f));
        target = null;
    }
}

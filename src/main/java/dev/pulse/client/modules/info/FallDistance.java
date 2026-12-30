package dev.pulse.client.modules.info;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class FallDistance extends TextHudModule {
    private float lastDistance;
    private long lastChanged;

    public FallDistance() {
        super("fall_distance", "Fall Distance", "Current fall distance and expected damage", Category.HUD, "cloud-rain");
    }

    @Override protected void onEnable() {
        lastDistance = 0;
        lastChanged = 0;
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (mc.thePlayer == null) return;
        float distance = mc.thePlayer.fallDistance;
        if (distance > 0) {
            lastDistance = distance;
            lastChanged = System.currentTimeMillis();
        }
    }

    @Override protected List<Line> lines(boolean preview) {
        if (preview && (mc.thePlayer == null || mc.thePlayer.fallDistance <= 0)) {
            ArrayList<Line> sample = new ArrayList<>(2);
            sample.add(new Line("FALL", "8.0"));
            sample.add(new Line("DMG", "5 h"));
            return sample;
        }
        if (mc.thePlayer == null) return Collections.emptyList();
        long now = System.currentTimeMillis();
        float distance = mc.thePlayer.fallDistance;
        if (distance <= 0 && (lastChanged == 0 || now - lastChanged > 3000)) return Collections.emptyList();
        float shown = distance > 0 ? distance : lastDistance;
        PotionEffect jump = mc.thePlayer.getActivePotionEffect(Potion.jump);
        int amplifier = jump == null ? -1 : jump.getAmplifier();
        int damage = InfoFormat.fallDamage(shown, amplifier);
        ArrayList<Line> lines = new ArrayList<>(2);
        lines.add(new Line("FALL", String.format(Locale.ROOT, "%.1f", shown)));
        lines.add(new Line("DMG", String.format(Locale.ROOT, "%.1f h", damage / 2.0f)));
        return lines;
    }
}

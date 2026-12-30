package dev.pulse.client.modules.info;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraft.world.entity.ai.attributes.Attributes;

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
        if (mc.player == null) return;
        float distance = (float) mc.player.fallDistance;
        if (distance > 0) {
            lastDistance = distance;
            lastChanged = System.currentTimeMillis();
        }
    }

    @Override protected List<Line> lines(boolean preview) {
        if (preview && (mc.player == null || mc.player.fallDistance <= 0)) {
            ArrayList<Line> sample = new ArrayList<>(2);
            sample.add(new Line("FALL", "8.0"));
            sample.add(new Line("DMG", "5 h"));
            return sample;
        }
        if (mc.player == null) return Collections.emptyList();
        long now = System.currentTimeMillis();
        float distance = (float) mc.player.fallDistance;
        if (distance <= 0 && (lastChanged == 0 || now - lastChanged > 3000)) return Collections.emptyList();
        float shown = distance > 0 ? distance : lastDistance;
        int damage = InfoFormat.fallDamage(shown, mc.player.getAttributeValue(Attributes.SAFE_FALL_DISTANCE), mc.player.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER));
        ArrayList<Line> lines = new ArrayList<>(2);
        lines.add(new Line("FALL", String.format(Locale.ROOT, "%.1f", shown)));
        lines.add(new Line("DMG", String.format(Locale.ROOT, "%.1f h", damage / 2.0f)));
        return lines;
    }
}

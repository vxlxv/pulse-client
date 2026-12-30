package dev.pulse.client.modules.scene;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.WorldRenderEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Theme;
import dev.pulse.client.render.WorldShapes;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;

import java.util.Locale;

public final class TntTimer extends Module {
    private static final int FUSE = 80;

    private final NumberSetting size = add(new NumberSetting("size", "Text size", "", 1, 0.5, 2, 0.1, "x"));
    private final NumberSetting distance = add(new NumberSetting("distance", "Maximum distance", "", 32, 8, 64, 4, " blocks"));

    public TntTimer() {
        super("tnt_timer", "TNT Timer", "Shows above lit TNT how many seconds are left. The game tells everyone how long the fuse is", Category.VISUAL, "bomb");
    }

    static String text(float ticks) { return String.format(Locale.ROOT, "%.1f", Math.max(0, ticks) / 20); }

    @SubscribeEvent public void onRender(WorldRenderEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.getCameraEntity() == null) return;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof PrimedTnt tnt) || entity.distanceTo(mc.getCameraEntity()) > distance.get()) continue;
            float left = tnt.getFuse() - event.partialTicks;
            int color = Colors.mix(Theme.DANGER, Theme.SUCCESS, Math.max(0, Math.min(1, left / FUSE)));
            WorldShapes.text(text(left), WorldShapes.position(tnt, event.partialTicks).add(0, 1.45, 0), color, 0.56f * size.asFloat());
        }
    }
}

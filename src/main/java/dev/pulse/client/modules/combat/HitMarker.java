package dev.pulse.client.modules.combat;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class HitMarker extends Module implements HitTracker.Listener {
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", 0xFFFFFFFF));
    private final ColorSetting killColor = add(new ColorSetting("killColor", "Colour when defeated", "", Theme.DANGER));
    private final NumberSetting size = add(new NumberSetting("size", "Size", "", 5, 2, 12, 0.5));
    private final NumberSetting gap = add(new NumberSetting("gap", "Gap", "", 4, 0, 12, 0.5));
    private final NumberSetting thickness = add(new NumberSetting("thickness", "Thickness", "", 1.2, 0.5, 4, 0.1));
    private final NumberSetting duration = add(new NumberSetting("duration", "Duration", "", 300, 100, 1000, 50, " ms"));

    private Entity target;
    private long hitAt;

    public HitMarker() {
        super("hit_marker", "Hit Marker", "Marks the crosshair when your attack does damage", Category.COMBAT, "x");
    }

    @Override protected void onDisable() { target = null; }

    @Override public void onHit(Entity hit) {
        target = hit;
        hitAt = System.currentTimeMillis();
    }

    @SubscribeEvent public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || target == null) return;
        float progress = (System.currentTimeMillis() - hitAt) / duration.asFloat();
        if (progress >= 1) {
            target = null;
            return;
        }
        boolean defeated = !target.isEntityAlive() || target instanceof EntityLivingBase && ((EntityLivingBase) target).getHealth() <= 0;
        int argb = Colors.alpha(defeated ? killColor.argb() : color.argb(), 1 - progress);
        float cx = event.resolution.getScaledWidth() / 2f;
        float cy = event.resolution.getScaledHeight() / 2f;
        float from = gap.asFloat();
        float to = from + size.asFloat();
        Render2D.setPixelScale(event.resolution.getScaleFactor());
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sy = -1; sy <= 1; sy += 2) Render2D.line(cx + sx * from, cy + sy * from, cx + sx * to, cy + sy * to, thickness.asFloat(), argb);
        }
    }
}

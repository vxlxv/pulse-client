package dev.pulse.client.modules.combat;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.event.WorldRenderEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Theme;
import dev.pulse.client.render.WorldShapes;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.Vec3;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Draws where visible projectiles have flown. It does not predict where they are going. */
public final class ProjectileTrails extends Module {
    private static final class Trail {
        final List<Vec3> points = new ArrayList<>();
        final List<Long> times = new ArrayList<>();
    }

    private final BooleanSetting arrows = add(new BooleanSetting("arrows", "Arrows", "", true));
    private final BooleanSetting thrown = add(new BooleanSetting("thrown", "Thrown items", "Pearls, snowballs, eggs and potions", true));
    private final BooleanSetting rainbow = add(new BooleanSetting("rainbow", "Rainbow", "", false));
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", Theme.CYAN), () -> !rainbow.on());
    private final NumberSetting length = add(new NumberSetting("length", "Length", "", 1, 0.2, 4, 0.1, " s"));
    private final NumberSetting lineWidth = add(new NumberSetting("lineWidth", "Line width", "", 2, 1, 6, 0.5, " px"));

    private final Map<Entity, Trail> trails = new HashMap<>();
    private ClientLevel world;

    public ProjectileTrails() {
        super("projectile_trails", "Projectile Trails", "Draws a fading line behind flying arrows and thrown items", Category.COMBAT, "spline");
    }

    @Override protected void onDisable() { trails.clear(); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        ClientLevel now = Minecraft.getInstance().level;
        if (event.phase != TickEvent.Phase.END) return;
        if (now != world) trails.clear();
        world = now;
        if (now == null) return;
        long time = System.currentTimeMillis();
        for (Entity entity : now.entitiesForRendering()) {
            boolean shown = entity instanceof AbstractArrow && arrows.on() || entity instanceof ThrowableProjectile && thrown.on();
            // An arrow stuck in a block stays loaded without moving.
            if (!shown || entity.getX() == entity.xo && entity.getY() == entity.yo && entity.getZ() == entity.zo) continue;
            Trail trail = trails.computeIfAbsent(entity, key -> new Trail());
            trail.points.add(entity.position());
            trail.times.add(time);
        }
        long oldest = time - (long) (length.get() * 1000);
        for (Iterator<Trail> all = trails.values().iterator(); all.hasNext(); ) {
            Trail trail = all.next();
            while (!trail.times.isEmpty() && trail.times.get(0) < oldest) {
                trail.times.remove(0);
                trail.points.remove(0);
            }
            if (trail.times.isEmpty()) all.remove();
        }
    }

    @SubscribeEvent public void onRender(WorldRenderEvent event) {
        int argb = rainbow.on() ? 0xFF000000 | Color.HSBtoRGB(System.currentTimeMillis() % 3000 / 3000f, 0.7f, 1) : color.argb();
        for (Trail trail : trails.values()) {
            int count = trail.points.size();
            for (int i = 1; i < count; i++) {
                WorldShapes.line(trail.points.get(i - 1), trail.points.get(i), Colors.alpha(argb, i / (count - 1.0)), lineWidth.asFloat());
            }
        }
    }
}

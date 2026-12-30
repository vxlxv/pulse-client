package dev.pulse.client.modules.combat;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Draws where visible projectiles have flown. It does not predict where they are going. */
public final class ProjectileTrails extends Module {
    private static final class Trail {
        final List<double[]> points = new ArrayList<>();
        final List<Long> times = new ArrayList<>();
    }

    private final BooleanSetting arrows = add(new BooleanSetting("arrows", "Arrows", "", true));
    private final BooleanSetting thrown = add(new BooleanSetting("thrown", "Thrown items", "Pearls, snowballs, eggs and potions", true));
    private final BooleanSetting rainbow = add(new BooleanSetting("rainbow", "Rainbow", "", false));
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", Theme.CYAN), () -> !rainbow.on());
    private final NumberSetting length = add(new NumberSetting("length", "Length", "", 1, 0.2, 4, 0.1, " s"));
    private final NumberSetting lineWidth = add(new NumberSetting("lineWidth", "Line width", "", 2, 1, 6, 0.5, " px"));

    private final Map<Entity, Trail> trails = new HashMap<>();
    private World world;

    public ProjectileTrails() {
        super("projectile_trails", "Projectile Trails", "Draws a fading line behind flying arrows and thrown items", Category.COMBAT, "spline");
    }

    @Override protected void onDisable() { trails.clear(); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        World now = Minecraft.getMinecraft().theWorld;
        if (event.phase != TickEvent.Phase.END) return;
        if (now != world) trails.clear();
        world = now;
        if (now == null) return;
        long time = System.currentTimeMillis();
        for (Entity entity : now.loadedEntityList) {
            boolean shown = entity instanceof EntityArrow && arrows.on() || entity instanceof EntityThrowable && thrown.on();
            // An arrow stuck in a block stays loaded without moving.
            if (!shown || entity.posX == entity.prevPosX && entity.posY == entity.prevPosY && entity.posZ == entity.prevPosZ) continue;
            Trail trail = trails.computeIfAbsent(entity, key -> new Trail());
            trail.points.add(new double[] {entity.posX, entity.posY, entity.posZ});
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

    @SubscribeEvent public void onRender(RenderWorldLastEvent event) {
        if (trails.isEmpty()) return;
        RenderManager camera = Minecraft.getMinecraft().getRenderManager();
        WorldRenderer buffer = Tessellator.getInstance().getWorldRenderer();
        GlStateManager.enableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        GL11.glLineWidth(lineWidth.asFloat());
        int argb = rainbow.on() ? 0xFF000000 | Color.HSBtoRGB(System.currentTimeMillis() % 3000 / 3000f, 0.7f, 1) : color.argb();
        for (Trail trail : trails.values()) {
            int count = trail.points.size();
            if (count < 2) continue;
            buffer.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION_COLOR);
            for (int i = 0; i < count; i++) {
                double[] point = trail.points.get(i);
                int alpha = (argb >>> 24) * i / (count - 1);
                buffer.pos(point[0] - camera.viewerPosX, point[1] - camera.viewerPosY, point[2] - camera.viewerPosZ)
                        .color(argb >> 16 & 255, argb >> 8 & 255, argb & 255, alpha).endVertex();
            }
            Tessellator.getInstance().draw();
        }
        GL11.glLineWidth(1);
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.depthMask(true);
    }
}

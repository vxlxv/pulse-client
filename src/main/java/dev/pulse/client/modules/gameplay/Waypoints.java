package dev.pulse.client.modules.gameplay;

import dev.pulse.client.PulseClient;
import dev.pulse.client.config.JsonFiles;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;


public final class Waypoints extends Module {
    static final int[] PALETTE = {Theme.PURPLE, Theme.CYAN, Theme.SUCCESS, Theme.WARNING, Theme.DANGER, 0xFFFF7AD9, 0xFF5B8CFF, 0xFFFFFFFF};
    private static final double BEAM_WIDTH = 0.22;

    private final BooleanSetting beam = add(new BooleanSetting("beam", "Beam", "Light column at the waypoint", true));
    private final BooleanSetting label = add(new BooleanSetting("label", "Label", "Name above the waypoint, also visible through blocks", true));
    private final BooleanSetting distance = add(new BooleanSetting("distance", "Distance", "Show the distance in the label", true), label::on);
    private final NumberSetting scale = add(new NumberSetting("scale", "Label size", "", 1, 0.5, 2, 0.1, "x"), label::on);
    private final NumberSetting maximum = add(new NumberSetting("maximum", "Maximum distance", "Hide waypoints further away", 5000, 100, 20000, 100, " blocks"));
    private final BooleanSetting death = add(new BooleanSetting("death", "Mark last death", "", true));

    private static final class Mark {
        final Waypoint waypoint;
        final double x;
        final double y;
        final double z;
        final double distance;

        Mark(Waypoint waypoint, double x, double y, double z, double distance) {
            this.waypoint = waypoint;
            this.x = x;
            this.y = y;
            this.z = z;
            this.distance = distance;
        }
    }

    private final Minecraft mc = Minecraft.getMinecraft();
    private final WaypointStore store = new WaypointStore();
    private final ScreenProjection camera = new ScreenProjection();
    private List<Mark> marks = Collections.emptyList();
    private Path file;
    private boolean wasDead;

    public Waypoints() {
        super("waypoints", "Waypoints", "Marks places in the world. Its key adds one where you stand", Category.UTILITY, "map-pin");
    }

    WaypointStore store() {
        if (file == null) {
            file = PulseClient.config().root().resolve("waypoints.json");
            store.read(JsonFiles.read(file));
        }
        return store;
    }

    void save() { JsonFiles.writeLater(file, store.toJson()); }

    /** Identifies the current server or singleplayer world, or null in menus. */
    String place() {
        if (mc.theWorld == null) return null;
        if (mc.getIntegratedServer() != null && mc.isSingleplayer()) return "world/" + mc.getIntegratedServer().getFolderName();
        String server = PulseClient.session().server();
        return server == null ? "unknown server" : server.toLowerCase(Locale.ROOT);
    }

    /** A waypoint at the player's feet, not stored yet. */
    Waypoint here(String name, int color) {
        return new Waypoint(name, place(), mc.thePlayer.dimension, MathHelper.floor_double(mc.thePlayer.posX), MathHelper.floor_double(mc.thePlayer.posY),
                MathHelper.floor_double(mc.thePlayer.posZ), color);
    }

    @Override public void onBindPressed() {
        if (!isEnabled() || mc.thePlayer == null) return;
        Waypoint waypoint = here(store().freeName(place()), PALETTE[store().in(place()).size() % PALETTE.length]);
        store().add(waypoint);
        save();
        PulseClient.notifications().success("Waypoint added", waypoint.name);
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null) return;
        boolean dead = mc.thePlayer.getHealth() <= 0;
        if (dead && !wasDead && death.on()) {
            store().setDeath(here(WaypointStore.DEATH, Theme.DANGER));
            save();
        }
        wasDead = dead;
    }

    @SubscribeEvent public void onWorld(RenderWorldLastEvent event) {
        marks = Collections.emptyList();
        if (mc.thePlayer == null || Privacy.get().hideCoordinates()) return;
        RenderManager viewer = mc.getRenderManager();
        // Beyond the far plane nothing is drawn, so distant waypoints are pulled closer along the line of sight.
        double reach = Math.max(24, mc.gameSettings.renderDistanceChunks * 16 * 0.8);
        List<Mark> visible = new ArrayList<>();
        for (Waypoint waypoint : store().in(place())) {
            if (!waypoint.visible || waypoint.dimension != mc.thePlayer.dimension) continue;
            double x = waypoint.x + 0.5 - viewer.viewerPosX;
            double y = waypoint.y - viewer.viewerPosY;
            double z = waypoint.z + 0.5 - viewer.viewerPosZ;
            double away = Math.sqrt(x * x + y * y + z * z);
            if (away > maximum.get()) continue;
            double pull = Math.min(1, reach / away);
            visible.add(new Mark(waypoint, x * pull, y * pull, z * pull, away));
        }
        if (visible.isEmpty()) return;
        visible.sort((a, b) -> Double.compare(b.distance, a.distance));
        camera.capture();
        marks = visible;
        if (beam.on()) for (Mark mark : visible) drawBeam(mark, viewer.viewerPosY);
    }

    private static void drawBeam(Mark mark, double viewerY) {
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.disableFog();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
        GlStateManager.depthMask(false);
        double fade = Math.min(1, Math.hypot(mark.x, mark.z) / 6);
        double width = BEAM_WIDTH * Math.max(1, Math.hypot(mark.x, mark.z) / 48);
        column(mark, -viewerY, 256 - viewerY, width, (int) (0x50 * fade));
        column(mark, -viewerY, 256 - viewerY, width * 0.45, (int) (0x90 * fade));
        GlStateManager.depthMask(true);
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1, 1, 1, 1);
    }

    private static void column(Mark mark, double bottom, double top, double half, int alpha) {
        int color = mark.waypoint.color;
        double[][] corners = {{-half, -half}, {half, -half}, {half, half}, {-half, half}, {-half, -half}};
        WorldRenderer buffer = Tessellator.getInstance().getWorldRenderer();
        buffer.begin(GL11.GL_QUAD_STRIP, DefaultVertexFormats.POSITION_COLOR);
        for (double[] corner : corners) {
            buffer.pos(mark.x + corner[0], bottom, mark.z + corner[1]).color(color >> 16 & 255, color >> 8 & 255, color & 255, alpha).endVertex();
            buffer.pos(mark.x + corner[0], top, mark.z + corner[1]).color(color >> 16 & 255, color >> 8 & 255, color & 255, alpha).endVertex();
        }
        Tessellator.getInstance().draw();
    }

    /** Drawn before everything else on the screen, so HUD elements stay on top. */
    @SubscribeEvent public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || !label.on() || marks.isEmpty()) return;
        // Forge sends this event while the world projection is still active.
        mc.entityRenderer.setupOverlayRendering();
        float w = event.resolution.getScaledWidth();
        float h = event.resolution.getScaledHeight();
        float size = scale.asFloat();
        Render2D.setPixelScale(event.resolution.getScaleFactor() * size);
        for (Mark mark : marks) {
            float[] at = camera.project(mark.x, mark.y + 1.6, mark.z, w, h);
            if (at == null) continue;
            GlStateManager.pushMatrix();
            GlStateManager.translate(at[0], at[1], 0);
            GlStateManager.scale(size, size, 1);
            drawLabel(mark);
            GlStateManager.popMatrix();
        }
        Render2D.setPixelScale(event.resolution.getScaleFactor());
        GlStateManager.color(1, 1, 1, 1);
    }

    private void drawLabel(Mark mark) {
        String name = Privacy.get().text(mark.waypoint.name);
        String away = distance.on() ? distanceText(mark.distance) : "";
        float nameWidth = Fonts.BOLD.width(name, 7.5f);
        float width = nameWidth + (away.isEmpty() ? 0 : Fonts.MEDIUM.width(away, 6.5f) + 4) + 16;
        Render2D.rounded(-width / 2, -7, width, 14, 5, Theme.HUD_BACKGROUND);
        Render2D.circle(-width / 2 + 7, 0, 2.5f, Colors.withAlpha(mark.waypoint.color, 0xFF));
        Fonts.BOLD.draw(name, -width / 2 + 12, -5, 7.5f, Theme.TEXT);
        Fonts.MEDIUM.draw(away, -width / 2 + 16 + nameWidth, -4.2f, 6.5f, Theme.TEXT_MUTED);
    }

    static String distanceText(double blocks) {
        return blocks < 1000 ? Math.round(blocks) + " m" : String.format(Locale.ROOT, "%.1f km", blocks / 1000);
    }
}

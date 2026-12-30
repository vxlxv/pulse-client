package dev.pulse.client.modules.gameplay;

import dev.pulse.client.PulseClient;
import dev.pulse.client.config.JsonFiles;
import dev.pulse.client.event.HudBackgroundEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.event.WorldRenderEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Gfx;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.ScaledResolution;
import dev.pulse.client.render.Theme;
import dev.pulse.client.render.WorldShapes;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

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

    private final Minecraft mc = Minecraft.getInstance();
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
        if (mc.level == null) return null;
        if (mc.getSingleplayerServer() != null && mc.isLocalServer()) return "world/" + mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).normalize().getFileName();
        String server = PulseClient.session().server();
        return server == null ? "unknown server" : server.toLowerCase(Locale.ROOT);
    }

    /** A waypoint at the player's feet, not stored yet. */
    Waypoint here(String name, int color) {
        return new Waypoint(name, place(), dimension(), Mth.floor(mc.player.getX()), Mth.floor(mc.player.getY()),
                Mth.floor(mc.player.getZ()), color);
    }

    @Override public void onBindPressed() {
        if (!isEnabled() || mc.player == null) return;
        Waypoint waypoint = here(store().freeName(place()), PALETTE[store().in(place()).size() % PALETTE.length]);
        store().add(waypoint);
        save();
        PulseClient.notifications().success("Waypoint added", waypoint.name);
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.player == null) return;
        boolean dead = mc.player.getHealth() <= 0;
        if (dead && !wasDead && death.on()) {
            store().setDeath(here(WaypointStore.DEATH, Theme.DANGER));
            save();
        }
        wasDead = dead;
    }

    @SubscribeEvent public void onWorld(WorldRenderEvent event) {
        marks = Collections.emptyList();
        if (mc.player == null || Privacy.get().hideCoordinates()) return;
        Vec3 viewer = WorldShapes.camera();
        // Beyond the far plane nothing is drawn, so distant waypoints are pulled closer along the line of sight.
        double reach = Math.max(24, mc.options.getEffectiveRenderDistance() * 16 * 0.8);
        List<Mark> visible = new ArrayList<>();
        for (Waypoint waypoint : store().in(place())) {
            if (!waypoint.visible || !waypoint.dimension.equals(dimension())) continue;
            double x = waypoint.x + 0.5 - viewer.x;
            double y = waypoint.y - viewer.y;
            double z = waypoint.z + 0.5 - viewer.z;
            double away = Math.sqrt(x * x + y * y + z * z);
            if (away > maximum.get()) continue;
            double pull = Math.min(1, reach / away);
            visible.add(new Mark(waypoint, x * pull, y * pull, z * pull, away));
        }
        if (visible.isEmpty()) return;
        visible.sort((a, b) -> Double.compare(b.distance, a.distance));
        camera.capture();
        marks = visible;
        if (beam.on()) for (Mark mark : visible) drawBeam(mark, viewer);
    }

    private void drawBeam(Mark mark, Vec3 viewer) {
        double fade = Math.min(1, Math.hypot(mark.x, mark.z) / 6);
        double width = BEAM_WIDTH * Math.max(1, Math.hypot(mark.x, mark.z) / 48);
        column(mark, viewer, width, (int) (0x50 * fade));
        column(mark, viewer, width * 0.45, (int) (0x90 * fade));
    }

    private void column(Mark mark, Vec3 viewer, double half, int alpha) {
        double x = viewer.x + mark.x;
        double z = viewer.z + mark.z;
        int argb = Colors.withAlpha(mark.waypoint.color, alpha);
        double[][] corners = {{-half, -half}, {half, -half}, {half, half}, {-half, half}, {-half, -half}};
        for (int i = 0; i < 4; i++) {
            Vec3 from = new Vec3(x + corners[i][0], mc.level.getMinY(), z + corners[i][1]);
            Vec3 to = new Vec3(x + corners[i + 1][0], mc.level.getMinY(), z + corners[i + 1][1]);
            double height = mc.level.getHeight();
            WorldShapes.quad(from, to, to.add(0, height, 0), from.add(0, height, 0), argb);
        }
    }

    String dimension() { return mc.level.dimension().identifier().toString(); }

    /** Drawn before everything else on the screen, so HUD elements stay on top. */
    @SubscribeEvent public void onOverlay(HudBackgroundEvent event) {
        if (!label.on() || marks.isEmpty()) return;
        ScaledResolution resolution = new ScaledResolution();
        float size = scale.asFloat();
        Render2D.setPixelScale(resolution.getScaleFactor() * size);
        for (Mark mark : marks) {
            float[] at = camera.project(mark.x, mark.y + 1.6, mark.z, (float) resolution.getScaledWidth(), (float) resolution.getScaledHeight());
            if (at == null) continue;
            Gfx.push();
            Gfx.translate(at[0], at[1]);
            Gfx.scale(size, size);
            drawLabel(mark);
            Gfx.pop();
        }
        Render2D.setPixelScale(resolution.getScaleFactor());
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

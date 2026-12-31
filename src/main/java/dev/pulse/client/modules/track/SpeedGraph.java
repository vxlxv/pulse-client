package dev.pulse.client.modules.track;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Locale;

public final class SpeedGraph extends HudModule {
    private static final float GRAPH = 24;
    private final NumberSetting seconds = add(new NumberSetting("seconds", "Time window", "Seconds of speed history shown", 10, 5, 30, 1, " s"));
    private final GraphWindow graph = new GraphWindow();
    private double lastX;
    private double lastZ;
    private World lastWorld;

    public SpeedGraph() {
        super("speed_graph", "Speed Graph", "Horizontal speed in blocks per second over a rolling time window", Category.HUD, "activity");
    }

    @Override protected void onEnable() {
        graph.clear();
        lastWorld = mc.theWorld;
        lastX = mc.thePlayer == null ? 0 : mc.thePlayer.posX;
        lastZ = mc.thePlayer == null ? 0 : mc.thePlayer.posZ;
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.theWorld == null) return;
        double x = mc.thePlayer.posX;
        double z = mc.thePlayer.posZ;
        double speed = 0;
        if (lastWorld == mc.theWorld) {
            double dx = x - lastX;
            double dz = z - lastZ;
            if (!DistanceLogic.isTeleport(dx, 0, dz)) speed = Math.sqrt(dx * dx + dz * dz) * 20;
        }
        graph.record(System.currentTimeMillis(), speed);
        lastWorld = mc.theWorld;
        lastX = x;
        lastZ = z;
    }

    @Override public float width(boolean preview) { return 126; }
    @Override public float height(boolean preview) { return GRAPH + 18; }

    @Override protected void draw(float partialTicks, boolean preview) {
        long now = System.currentTimeMillis();
        int window = seconds.asInt();
        double[] values = preview ? sample(window) : graph.shown(now, window);
        double highest = 0;
        for (double value : values) if (value > highest) highest = value;
        double current = preview ? 5.2 : graph.current(now);
        text("SPEED " + String.format(Locale.ROOT, "%.1f", current) + "  HIGH " + String.format(Locale.ROOT, "%.1f", highest), 6, 3, textColor.argb());
        highest = Math.max(1, highest);
        float bottom = 14 + GRAPH;
        Render2D.rect(6, bottom, 114, 0.5f, 0x40FFFFFF);
        for (int i = 1; i < window; i++) {
            float x1 = 6 + (i - 1) * 114f / (window - 1);
            float x2 = 6 + i * 114f / (window - 1);
            Render2D.line(x1, bottom - (float) (GRAPH * values[i - 1] / highest), x2,
                    bottom - (float) (GRAPH * values[i] / highest), 1, Theme.secondary());
        }
    }

    private static double[] sample(int seconds) {
        double[] values = new double[seconds];
        for (int i = 0; i < seconds; i++) values[i] = i % 5 == 0 ? 5.2 : i % 3 == 0 ? 3.4 : 1.2;
        return values;
    }
}

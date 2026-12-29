package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class FrametimeGraph extends HudModule {
    private static final int SAMPLES = 100;
    private static final float GRAPH = 30;

    private final NumberSetting range = add(new NumberSetting("range", "Range", "Frame time at the top of the graph", 50, 10, 100, 5, " ms"));
    private final ColorSetting barColor = add(new ColorSetting("barColor", "Graph colour", "", Theme.CYAN));

    private final RollingStats frames = new RollingStats(SAMPLES);
    private long lastFrame;
    private long textAt;
    private String summary = "";

    public FrametimeGraph() {
        super("frametime_graph", "Frametime Graph", "Live graph of frame times with the average and 1% low FPS", Category.PERFORMANCE, "activity", 2, 0, -108, 44);
    }

    @Override public String[] keywords() { return new String[] {"fps", "lag", "stutter"}; }

    @Override protected void onEnable() {
        frames.clear();
        lastFrame = 0;
        textAt = 0;
    }

    @SubscribeEvent public void onFrame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        long now = System.nanoTime();
        if (lastFrame != 0) frames.add((now - lastFrame) / 1.0e6);
        lastFrame = now;
    }

    @Override public float width(boolean preview) { return SAMPLES + 12; }
    @Override public float height(boolean preview) { return GRAPH + 20; }

    @Override protected void draw(float partialTicks, boolean preview) {
        long now = System.currentTimeMillis();
        if (now - textAt > 500 && frames.size() > 0) {
            textAt = now;
            summary = HudFormat.decimal(frames.average()) + " ms   1% " + Math.round(1000 / Math.max(0.01, frames.slowest(0.01))) + " fps";
        }
        text(summary, 6, 3, textColor.argb());
        float bottom = 15 + GRAPH;
        Render2D.rect(6, bottom, SAMPLES, 0.5f, 0x40FFFFFF);
        double top = range.get();
        for (int i = 0; i < frames.size(); i++) {
            double ms = frames.get(i);
            float h = (float) Math.max(0.5, Math.min(1, ms / top) * GRAPH);
            int color = ms > 50 ? Theme.DANGER : ms > 25 ? Theme.WARNING : barColor.argb();
            Render2D.rect(6 + SAMPLES - frames.size() + i, bottom - h, 1, h, color);
        }
    }
}

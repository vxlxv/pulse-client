package dev.pulse.client.modules.track;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.modules.hud.ClickCounter;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class CpsGraph extends HudModule {
    private static final float GRAPH = 24;
    private final NumberSetting seconds = add(new NumberSetting("seconds", "Time window", "Seconds of click history shown", 10, 5, 30, 1, " s"));
    private final ModeSetting style = add(new ModeSetting("style", "Style", "How to draw the graph", "Line", "Bars"));
    private final ColorSetting leftColor = add(new ColorSetting("leftColor", "Left click colour", "", Theme.CYAN));
    private final ColorSetting rightColor = add(new ColorSetting("rightColor", "Right click colour", "", Theme.PURPLE));
    private final GraphWindow left = new GraphWindow();
    private final GraphWindow right = new GraphWindow();
    private final ClickCounter leftNow = new ClickCounter();
    private final ClickCounter rightNow = new ClickCounter();

    public CpsGraph() {
        super("cps_graph", "CPS Graph", "Left and right clicks per second over a rolling time window", Category.HUD, "chart-line");
    }

    @Override protected void onEnable() {
        left.clear();
        right.clear();
        leftNow.clear();
        rightNow.clear();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onMouse(MouseEvent event) {
        if (!event.buttonstate) return;
        long now = System.currentTimeMillis();
        if (event.button == 0) {
            left.add(now, 1);
            leftNow.click(now);
        } else if (event.button == 1) {
            right.add(now, 1);
            rightNow.click(now);
        }
    }

    @Override public float width(boolean preview) { return 126; }
    @Override public float height(boolean preview) { return GRAPH + 18; }

    @Override protected void draw(float partialTicks, boolean preview) {
        long now = System.currentTimeMillis();
        int window = seconds.asInt();
        double[] l = preview ? sample(window, 7) : left.shown(now, window);
        double[] r = preview ? sample(window, 5) : right.shown(now, window);
        double highest = 0;
        for (double value : l) if (value > highest) highest = value;
        for (double value : r) if (value > highest) highest = value;
        int leftCount = leftNow.count(now);
        int rightCount = rightNow.count(now);
        highest = Math.max(highest, Math.max(leftCount, rightCount));
        String label = preview ? "L 7  R 5  HIGH " + (int) highest : "L " + leftCount + "  R " + rightCount + "  HIGH " + (int) highest;
        text(label, 6, 3, textColor.argb());
        highest = Math.max(1, highest);
        float bottom = 14 + GRAPH;
        Render2D.rect(6, bottom, 114, 0.5f, 0x40FFFFFF);
        if (style.is("Bars")) {
            for (int i = 0; i < window; i++) {
                float x = 6 + i * 114f / window;
                float lw = 114f / window - 1;
                Render2D.rect(x, bottom - (float) (GRAPH * l[i] / highest), lw * 0.45f, (float) (GRAPH * l[i] / highest), leftColor.argb());
                Render2D.rect(x + lw * 0.55f, bottom - (float) (GRAPH * r[i] / highest), lw * 0.45f, (float) (GRAPH * r[i] / highest), rightColor.argb());
            }
        } else {
            for (int i = 1; i < window; i++) {
                float x1 = 6 + (i - 1) * 114f / (window - 1);
                float x2 = 6 + i * 114f / (window - 1);
                Render2D.line(x1, bottom - (float) (GRAPH * l[i - 1] / highest), x2, bottom - (float) (GRAPH * l[i] / highest), 1, leftColor.argb());
                Render2D.line(x1, bottom - (float) (GRAPH * r[i - 1] / highest), x2, bottom - (float) (GRAPH * r[i] / highest), 1, rightColor.argb());
            }
        }
    }

    private static double[] sample(int seconds, int base) {
        double[] values = new double[seconds];
        for (int i = 0; i < seconds; i++) values[i] = i % 4 == 0 ? base : i % 3 == 0 ? base * 0.5 : base * 0.25;
        return values;
    }
}

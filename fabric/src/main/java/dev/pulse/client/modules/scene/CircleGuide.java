package dev.pulse.client.modules.scene;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.WorldRenderEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Theme;
import dev.pulse.client.render.WorldShapes;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

public final class CircleGuide extends Module {
    private final NumberSetting radius = add(new NumberSetting("radius", "Radius", "", 8, 1, 64, 1, " blocks"));
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", Theme.CYAN));

    private List<double[]> lines = new ArrayList<>();
    private int[] center;
    private int drawnRadius;
    private Object world;

    public CircleGuide() {
        super("circle_guide", "Circle Guide", "Shows which blocks form a circle. Its key sets the centre on the block you look at, or removes it", Category.WORLD, "circle-dashed");
    }

    @Override protected void onDisable() { center = null; }

    @Override public void onBindPressed() {
        if (!isEnabled()) return;
        center = center == null ? Ruler.target() : null;
        drawnRadius = 0;
        world = Minecraft.getInstance().level;
    }

    @SubscribeEvent public void onRender(WorldRenderEvent event) {
        if (world != Minecraft.getInstance().level) center = null;
        if (center == null) return;
        if (drawnRadius != radius.asInt()) {
            drawnRadius = radius.asInt();
            lines = RingCells.outlines(RingCells.of(drawnRadius), center[0], center[1] + 1.02, center[2]);
        }
        WorldShapes.lines(lines, color.argb(), 2);
    }
}

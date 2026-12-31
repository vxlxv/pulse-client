package dev.pulse.client.modules.scene;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.event.WorldRenderEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Theme;
import dev.pulse.client.render.WorldShapes;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class Breadcrumbs extends Module {
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", Theme.CYAN));
    private final NumberSetting length = add(new NumberSetting("length", "Length", "How much of your way stays visible", 300, 50, 1000, 50, " points"));
    private final NumberSetting lineWidth = add(new NumberSetting("lineWidth", "Line width", "", 2.5, 1, 6, 0.5, " px"));

    private final PathPoints path = new PathPoints();
    private Object world;

    public Breadcrumbs() {
        super("breadcrumbs", "Breadcrumbs", "Draws the way you walked, so you find back out of a cave", Category.WORLD, "route");
    }

    @Override protected void onDisable() { path.clear(); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.player == null) return;
        if (world != mc.level) path.clear();
        world = mc.level;
        path.add(mc.player.getX(), mc.player.getY() + 0.1, mc.player.getZ(), length.asInt());
    }

    @SubscribeEvent public void onRender(WorldRenderEvent event) { WorldShapes.lines(path.segments(), color.argb(), lineWidth.asFloat()); }
}

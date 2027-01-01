package dev.pulse.client.modules.scene;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.event.WorldRenderEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Theme;
import dev.pulse.client.render.WorldShapes;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

public final class LandingRing extends Module {
    private static final int TICKS = 12;
    private static final int CORNERS = 36;

    private final NumberSetting minimum = add(new NumberSetting("minimum", "From a fall of", "", 1, 0.5, 5, 0.5, " blocks"));
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", Theme.CYAN));

    private double[] place;
    private double highest;
    private boolean falling;
    private float size;
    private int age;
    private Object world;

    public LandingRing() {
        super("landing_ring", "Landing Ring", "A ring that spreads on the ground where you land. Only you can see it", Category.VISUAL, "circle-dot");
    }

    @Override protected void onDisable() {
        place = null;
        falling = false;
    }

    /** Radius of the ring for the height of the fall. */
    static float size(double fall) { return (float) Math.min(4, 1 + fall * 0.3); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.player == null || mc.isPaused()) return;
        if (world != mc.level) onDisable();
        world = mc.level;
        if (place != null && ++age >= TICKS) place = null;
        boolean free = mc.player.getAbilities().flying || mc.player.isPassenger() || mc.player.isInWater();
        boolean ground = mc.player.onGround();
        if (free) {
            falling = false;
        } else if (!ground) {
            highest = falling ? Math.max(highest, mc.player.getY()) : mc.player.getY();
            falling = true;
        } else if (falling) {
            falling = false;
            double fall = highest - mc.player.getY();
            if (fall < minimum.get()) return;
            place = new double[] {mc.player.getX(), mc.player.getY() + 0.03, mc.player.getZ()};
            size = size(fall);
            age = 0;
        }
    }

    @SubscribeEvent public void onRender(WorldRenderEvent event) {
        if (place == null) return;
        float time = Math.min(1, (age + event.partialTicks) / TICKS);
        double radius = size * (1 - (1 - time) * (1 - time));
        List<double[]> lines = new ArrayList<>();
        for (int i = 0; i < CORNERS; i++) {
            double a = Math.PI * 2 * i / CORNERS;
            double b = Math.PI * 2 * (i + 1) / CORNERS;
            lines.add(new double[] {place[0] + Math.cos(a) * radius, place[1], place[2] + Math.sin(a) * radius, place[0] + Math.cos(b) * radius, place[1], place[2] + Math.sin(b) * radius});
        }
        WorldShapes.lines(lines, Colors.alpha(color.argb(), 1 - time), 4);
    }
}

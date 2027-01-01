package dev.pulse.client.modules.scene;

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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

public final class MotionTrail extends Module {
    private final NumberSetting length = add(new NumberSetting("length", "Length", "", 1.5, 0.5, 4, 0.5, " s"));
    private final ColorSetting start = add(new ColorSetting("start", "Colour at you", "", Theme.PURPLE));
    private final ColorSetting end = add(new ColorSetting("end", "Colour at the end", "", Theme.CYAN));
    private final BooleanSetting firstPerson = add(new BooleanSetting("firstPerson", "Also in first person", "", true));

    private final Deque<double[]> points = new ArrayDeque<>();
    private Object world;

    public MotionTrail() {
        super("motion_trail", "Motion Trail", "A ribbon of light that follows you and fades. Only you can see it", Category.VISUAL, "wind");
    }

    @Override protected void onDisable() { points.clear(); }

    /** Opacity of a part of the trail: full at the player, nothing at the end. */
    static double strength(int index, int count) { return count < 2 ? 0 : index / (double) (count - 1); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.player == null || mc.isPaused()) return;
        double[] last = points.peekLast();
        if (world != mc.level || last != null && Math.abs(last[0] - mc.player.getX()) + Math.abs(last[1] - mc.player.getY()) + Math.abs(last[2] - mc.player.getZ()) > 20) points.clear();
        world = mc.level;
        points.addLast(new double[] {mc.player.getX(), mc.player.getY(), mc.player.getZ()});
        while (points.size() > length.get() * 20) points.removeFirst();
    }

    @SubscribeEvent public void onRender(WorldRenderEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (!firstPerson.on() && mc.options.getCameraType().isFirstPerson()) return;
        double[] last = null;
        int index = 0;
        for (double[] point : points) {
            double strength = strength(index++, points.size());
            if (last != null && !Arrays.equals(last, point)) {
                int color = Colors.alpha(Colors.mix(end.argb(), start.argb(), (float) strength), strength);
                List<double[]> lines = new ArrayList<>();
                for (double height = 0.15; height < 1; height += 0.35) lines.add(new double[] {last[0], last[1] + height, last[2], point[0], point[1] + height, point[2]});
                WorldShapes.lines(lines, color, 3);
            }
            last = point;
        }
    }
}

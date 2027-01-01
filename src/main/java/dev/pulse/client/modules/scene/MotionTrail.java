package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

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
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.isGamePaused()) return;
        double[] last = points.peekLast();
        if (world != mc.theWorld || last != null && Math.abs(last[0] - mc.thePlayer.posX) + Math.abs(last[1] - mc.thePlayer.posY) + Math.abs(last[2] - mc.thePlayer.posZ) > 20) points.clear();
        world = mc.theWorld;
        points.addLast(new double[] {mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ});
        while (points.size() > length.get() * 20) points.removeFirst();
    }

    @SubscribeEvent public void onRender(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!firstPerson.on() && mc.gameSettings.thirdPersonView == 0) return;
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

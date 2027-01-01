package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

public final class MirrorGuide extends Module {
    private static final int LENGTH = 24;

    private final ModeSetting axis = add(new ModeSetting("axis", "Mirror", "", "East and west", "North and south", "Both"));
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", Theme.PURPLE));

    private int[] center;
    private Object world;

    public MirrorGuide() {
        super("mirror_guide", "Mirror Guide", "Marks the mirrored place of the block you look at. Its key sets the middle there, or removes it", Category.WORLD, "flip-horizontal");
    }

    /** The mirrored blocks, seen from the block in the middle. */
    static List<int[]> mirrored(int[] block, int[] center, String axis) {
        List<int[]> result = new ArrayList<>();
        int x = 2 * center[0] - block[0];
        int z = 2 * center[2] - block[2];
        if (!axis.equals("North and south")) result.add(new int[] {x, block[1], block[2]});
        if (!axis.equals("East and west")) result.add(new int[] {block[0], block[1], z});
        if (axis.equals("Both")) result.add(new int[] {x, block[1], z});
        return result;
    }

    @Override protected void onDisable() { center = null; }

    @Override public void onBindPressed() {
        if (!isEnabled()) return;
        center = center == null ? Ruler.target() : null;
        world = Minecraft.getMinecraft().theWorld;
    }

    @SubscribeEvent public void onRender(RenderWorldLastEvent event) {
        if (world != Minecraft.getMinecraft().theWorld) center = null;
        if (center == null) return;
        double x = center[0] + 0.5;
        double y = center[1] + 1.02;
        double z = center[2] + 0.5;
        List<double[]> lines = new ArrayList<>();
        if (!axis.is("North and south")) lines.add(new double[] {x, y, z - LENGTH, x, y, z + LENGTH});
        if (!axis.is("East and west")) lines.add(new double[] {x - LENGTH, y, z, x + LENGTH, y, z});
        WorldShapes.lines(lines, color.argb(), 2);
        int[] block = Ruler.target();
        if (block == null) return;
        WorldShapes.begin();
        for (int[] m : mirrored(block, center, axis.get())) {
            WorldShapes.outline(new AxisAlignedBB(m[0] - 0.005, m[1] - 0.005, m[2] - 0.005, m[0] + 1.005, m[1] + 1.005, m[2] + 1.005), color.argb(), 2.5f);
        }
        WorldShapes.end();
    }
}

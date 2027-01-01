package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

public final class BuildGrid extends Module {
    private static final int REACH = 32;

    private final NumberSetting spacing = add(new NumberSetting("spacing", "Spacing", "", 5, 2, 16, 1, " blocks"));
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", 0x90FFFFFF));

    public BuildGrid() {
        super("build_grid", "Build Grid", "Lines on the ground at your height, every few blocks, for even spacing", Category.WORLD, "grid-2x2");
    }

    /** Multiples of the spacing around a position. They stay in place while the player moves. */
    static int[] marks(double position, int spacing, int reach) {
        int first = (int) Math.ceil((position - reach) / spacing);
        int last = (int) Math.floor((position + reach) / spacing);
        int[] marks = new int[last - first + 1];
        for (int i = 0; i < marks.length; i++) marks[i] = (first + i) * spacing;
        return marks;
    }

    @SubscribeEvent public void onRender(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        double y = Math.floor(mc.thePlayer.posY + 0.01) + 0.02;
        List<double[]> lines = new ArrayList<>();
        for (int x : marks(mc.thePlayer.posX, spacing.asInt(), REACH)) lines.add(new double[] {x, y, mc.thePlayer.posZ - REACH, x, y, mc.thePlayer.posZ + REACH});
        for (int z : marks(mc.thePlayer.posZ, spacing.asInt(), REACH)) lines.add(new double[] {mc.thePlayer.posX - REACH, y, z, mc.thePlayer.posX + REACH, y, z});
        WorldShapes.lines(lines, color.argb(), 1.5f);
    }
}

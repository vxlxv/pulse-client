package dev.pulse.client.modules.scene;

import dev.pulse.client.PulseClient;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.WorldRenderEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Theme;
import dev.pulse.client.render.WorldShapes;
import dev.pulse.client.setting.ColorSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Locale;

public final class Ruler extends Module {
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", Theme.PURPLE));

    private int[] from;
    private int[] to;
    private Object world;

    public Ruler() {
        super("ruler", "Ruler", "Measures blocks. Its key marks the block you look at, then a second one, then clears both", Category.WORLD, "ruler");
    }

    /** Blocks from one block to the other, both counted: "5 x 1 x 3". */
    static String size(int[] a, int[] b) {
        return Math.abs(a[0] - b[0]) + 1 + " x " + (Math.abs(a[1] - b[1]) + 1) + " x " + (Math.abs(a[2] - b[2]) + 1);
    }

    static double distance(int[] a, int[] b) {
        return Math.sqrt(Math.pow(a[0] - b[0], 2) + Math.pow(a[1] - b[1], 2) + Math.pow(a[2] - b[2], 2));
    }

    @Override protected void onDisable() { clear(); }

    private void clear() {
        from = null;
        to = null;
    }

    @Override public void onBindPressed() {
        if (!isEnabled()) return;
        int[] block = target();
        if (to != null) clear();
        else if (block == null) PulseClient.notifications().info("ruler", "Ruler", "Look at a block to mark it");
        else if (from == null) from = block;
        else to = block;
    }

    /** The block under the crosshair, or null. */
    private static int[] target() {
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return null;
        BlockPos position = hit.getBlockPos();
        return new int[] {position.getX(), position.getY(), position.getZ()};
    }

    @SubscribeEvent public void onRender(WorldRenderEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (world != mc.level) clear();
        world = mc.level;
        if (from == null) return;
        int[] end = to == null ? target() : to;
        if (end == null) end = from;
        double[] low = new double[3];
        double[] high = new double[3];
        for (int i = 0; i < 3; i++) {
            low[i] = Math.min(from[i], end[i]) - 0.005;
            high[i] = Math.max(from[i], end[i]) + 1.005;
        }
        AABB box = new AABB(low[0], low[1], low[2], high[0], high[1], high[2]);
        WorldShapes.outline(box, color.argb(), 2.5f);
        String text = size(from, end) + "  (" + String.format(Locale.ROOT, "%.1f", distance(from, end)) + " m)";
        double x = (low[0] + high[0]) / 2;
        double y = high[1] + 0.35;
        double z = (low[2] + high[2]) / 2;
        // The text grows with the distance, so it stays readable and never fills the picture.
        double away = Math.sqrt(mc.player.getEyePosition().distanceToSqr(x, y, z));
        WorldShapes.text(text, x, y, z, 0xFFFFFFFF, (float) Math.max(0.15, Math.min(3, away * 0.13)));
    }
}

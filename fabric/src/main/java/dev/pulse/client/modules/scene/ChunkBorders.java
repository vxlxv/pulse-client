package dev.pulse.client.modules.scene;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.WorldRenderEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.WorldShapes;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class ChunkBorders extends Module {
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", 0xB08B5CFF));
    private final ColorSetting cornerColor = add(new ColorSetting("cornerColor", "Corner colour", "", 0xFF22D3EE));
    private final NumberSetting spacing = add(new NumberSetting("spacing", "Grid spacing", "", 4, 2, 16, 2, " blocks"));
    private final NumberSetting height = add(new NumberSetting("height", "Height", "Above and below you", 32, 8, 128, 8, " blocks"));

    public ChunkBorders() {
        super("chunk_borders", "Chunk Borders", "Draws the borders of the chunk you are in", Category.WORLD, "grid-3x3");
    }

    @SubscribeEvent public void onRender(WorldRenderEvent event) {
        Minecraft mc = Minecraft.getInstance();
        Entity viewer = mc.getCameraEntity();
        if (viewer == null) return;
        int minX = viewer.chunkPosition().getMinBlockX();
        int minZ = viewer.chunkPosition().getMinBlockZ();
        int step = spacing.asInt();
        int bottom = Math.floorDiv(Math.max(mc.level.getMinY(), (int) viewer.getY() - height.asInt()), step) * step;
        int top = Math.min(mc.level.getMaxY() + 1, (int) viewer.getY() + height.asInt());
        for (int offset = step; offset < 16; offset += step) {
            line(color, minX + offset, bottom, minZ, minX + offset, top, minZ);
            line(color, minX + offset, bottom, minZ + 16, minX + offset, top, minZ + 16);
            line(color, minX, bottom, minZ + offset, minX, top, minZ + offset);
            line(color, minX + 16, bottom, minZ + offset, minX + 16, top, minZ + offset);
        }
        for (int y = bottom; y <= top; y += step) {
            line(color, minX, y, minZ, minX + 16, y, minZ);
            line(color, minX, y, minZ + 16, minX + 16, y, minZ + 16);
            line(color, minX, y, minZ, minX, y, minZ + 16);
            line(color, minX + 16, y, minZ, minX + 16, y, minZ + 16);
        }
        for (int x = minX; x <= minX + 16; x += 16) for (int z = minZ; z <= minZ + 16; z += 16) line(cornerColor, x, bottom, z, x, top, z);
    }

    private static void line(ColorSetting color, double x1, double y1, double z1, double x2, double y2, double z2) {
        WorldShapes.line(new Vec3(x1, y1, z1), new Vec3(x2, y2, z2), color.argb(), 1.5f);
    }
}

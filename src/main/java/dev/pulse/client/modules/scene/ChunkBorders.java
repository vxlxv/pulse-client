package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public final class ChunkBorders extends Module {
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", 0xB08B5CFF));
    private final ColorSetting cornerColor = add(new ColorSetting("cornerColor", "Corner colour", "", 0xFF22D3EE));
    private final NumberSetting spacing = add(new NumberSetting("spacing", "Grid spacing", "", 4, 2, 16, 2, " blocks"));
    private final NumberSetting height = add(new NumberSetting("height", "Height", "Above and below you", 32, 8, 128, 8, " blocks"));

    public ChunkBorders() {
        super("chunk_borders", "Chunk Borders", "Draws the borders of the chunk you are in", Category.WORLD, "grid-3x3");
    }

    @SubscribeEvent public void onRender(RenderWorldLastEvent event) {
        Entity viewer = Minecraft.getMinecraft().getRenderViewEntity();
        if (viewer == null) return;
        int minX = viewer.chunkCoordX << 4;
        int minZ = viewer.chunkCoordZ << 4;
        int step = spacing.asInt();
        int bottom = Math.floorDiv(Math.max(0, (int) viewer.posY - height.asInt()), step) * step;
        int top = Math.min(256, (int) viewer.posY + height.asInt());
        WorldShapes.begin();
        GL11.glLineWidth(1.5f);
        WorldRenderer buffer = Tessellator.getInstance().getWorldRenderer();
        WorldShapes.color(color.argb());
        buffer.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION);
        for (int offset = step; offset < 16; offset += step) {
            line(buffer, minX + offset, bottom, minZ, minX + offset, top, minZ);
            line(buffer, minX + offset, bottom, minZ + 16, minX + offset, top, minZ + 16);
            line(buffer, minX, bottom, minZ + offset, minX, top, minZ + offset);
            line(buffer, minX + 16, bottom, minZ + offset, minX + 16, top, minZ + offset);
        }
        for (int y = bottom; y <= top; y += step) {
            line(buffer, minX, y, minZ, minX + 16, y, minZ);
            line(buffer, minX, y, minZ + 16, minX + 16, y, minZ + 16);
            line(buffer, minX, y, minZ, minX, y, minZ + 16);
            line(buffer, minX + 16, y, minZ, minX + 16, y, minZ + 16);
        }
        Tessellator.getInstance().draw();
        GL11.glLineWidth(3);
        WorldShapes.color(cornerColor.argb());
        buffer.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION);
        for (int x = minX; x <= minX + 16; x += 16) for (int z = minZ; z <= minZ + 16; z += 16) line(buffer, x, bottom, z, x, top, z);
        Tessellator.getInstance().draw();
        WorldShapes.end();
    }

    private static void line(WorldRenderer buffer, double x1, double y1, double z1, double x2, double y2, double z2) {
        buffer.pos(x1, y1, z1).endVertex();
        buffer.pos(x2, y2, z2).endVertex();
    }
}

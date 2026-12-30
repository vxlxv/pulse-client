package dev.pulse.client.modules.scene;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.AxisAlignedBB;
import org.lwjgl.opengl.GL11;

/** Coloured shapes at world coordinates, hidden behind blocks like everything else. */
final class WorldShapes {
    private WorldShapes() { }

    static void begin() {
        RenderManager camera = Minecraft.getMinecraft().getRenderManager();
        GlStateManager.pushMatrix();
        GlStateManager.translate(-camera.viewerPosX, -camera.viewerPosY, -camera.viewerPosZ);
        GlStateManager.enableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
    }

    static void end() {
        GL11.glLineWidth(1);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.depthMask(true);
        GlStateManager.popMatrix();
    }

    static void color(int argb) {
        GlStateManager.color((argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f, (argb >>> 24) / 255f);
    }

    static void outline(AxisAlignedBB box, int argb, float width) {
        color(argb);
        GL11.glLineWidth(width);
        RenderGlobal.drawSelectionBoundingBox(box);
    }

    static void fill(AxisAlignedBB box, int argb) {
        color(argb);
        WorldRenderer buffer = Tessellator.getInstance().getWorldRenderer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        for (double y : new double[] {box.minY, box.maxY}) {
            quad(buffer, box.minX, y, box.minZ, box.maxX, y, box.minZ, box.maxX, y, box.maxZ, box.minX, y, box.maxZ);
        }
        for (double z : new double[] {box.minZ, box.maxZ}) {
            quad(buffer, box.minX, box.minY, z, box.maxX, box.minY, z, box.maxX, box.maxY, z, box.minX, box.maxY, z);
        }
        for (double x : new double[] {box.minX, box.maxX}) {
            quad(buffer, x, box.minY, box.minZ, x, box.minY, box.maxZ, x, box.maxY, box.maxZ, x, box.maxY, box.minZ);
        }
        Tessellator.getInstance().draw();
    }

    private static void quad(WorldRenderer buffer, double... points) {
        for (int i = 0; i < points.length; i += 3) buffer.pos(points[i], points[i + 1], points[i + 2]).endVertex();
    }
}

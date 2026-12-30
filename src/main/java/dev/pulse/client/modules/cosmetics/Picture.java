package dev.pulse.client.modules.cosmetics;

import dev.pulse.client.render.Render2D;
import dev.pulse.client.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;

import java.awt.image.BufferedImage;

/** An uploaded picture for the menu, and the figure of the own player. */
final class Picture {
    private final DynamicTexture texture;

    Picture(BufferedImage image) { texture = new DynamicTexture(image); }

    void draw(float x, float y, float w, float h) { Render2D.image(texture.getGlTextureId(), x, y, w, h, 1); }

    void close() { texture.deleteGlTexture(); }

    static boolean hasPlayer() { return Minecraft.getMinecraft().thePlayer != null; }

    /** The figure from the front, turned towards the mouse, or from behind. */
    static void player(Ui ui, float x, float y, float w, float h, boolean back) {
        float cx = x + w / 2;
        float scale = h / 2.15f;
        GlStateManager.pushMatrix();
        GlStateManager.translate(cx, y + h, 100);
        if (back) GlStateManager.rotate(155, 0, 1, 0);
        GlStateManager.enableDepth();
        GlStateManager.color(1, 1, 1, 1);
        GuiInventory.drawEntityOnScreen(0, 0, Math.round(scale), back ? 0 : cx - ui.mouseX(), back ? 0 : y + h * 0.2f - ui.mouseY(), Minecraft.getMinecraft().thePlayer);
        GlStateManager.popMatrix();
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.disableLighting();
    }
}

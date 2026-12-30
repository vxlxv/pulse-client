package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

import java.nio.ByteBuffer;

/** Mixes each picture of the world with the previous one. The HUD and menus stay sharp. */
public final class MotionBlur extends Module {
    private static MotionBlur instance;

    private final NumberSetting strength = add(new NumberSetting("strength", "Strength", "The same at every frame rate", 40, 5, 90, 5, "%"));

    private int texture = -1;
    private int width;
    private int height;
    private long lastFrame;

    public MotionBlur() {
        super("motion_blur", "Motion Blur", "Lets movements leave a soft trail", Category.VISUAL, "wind");
        instance = this;
    }

    @Override protected void onDisable() {
        if (texture >= 0) GlStateManager.deleteTexture(texture);
        texture = -1;
    }

    /** Share of the old picture that is left after the given time. The setting refers to 60 frames per second. */
    static float remaining(double strength, double seconds) { return (float) Math.pow(strength, seconds * 60); }

    /** Called when the world is finished and nothing of the interface has been drawn. */
    public static void afterWorld() { if (instance != null && instance.isEnabled()) instance.blend(); }

    private void blend() {
        Minecraft mc = Minecraft.getMinecraft();
        long now = System.nanoTime();
        double seconds = (now - lastFrame) / 1.0e9;
        lastFrame = now;
        boolean usable = texture >= 0 && width == mc.displayWidth && height == mc.displayHeight && seconds < 0.25;
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GlStateManager.enableTexture2D();
        if (usable) draw(remaining(strength.get() / 100, seconds));
        else allocate(mc.displayWidth, mc.displayHeight);
        GlStateManager.bindTexture(texture);
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);
    }

    private void allocate(int w, int h) {
        if (texture < 0) texture = GL11.glGenTextures();
        width = w;
        height = h;
        GlStateManager.bindTexture(texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGB8, w, h, 0, GL11.GL_RGB, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
    }

    private void draw(float alpha) {
        GlStateManager.matrixMode(GL11.GL_PROJECTION);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0, 1, 0, 1, -1, 1);
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        GlStateManager.disableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(1, 1, 1, alpha);
        GlStateManager.bindTexture(texture);
        WorldRenderer buffer = Tessellator.getInstance().getWorldRenderer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        buffer.pos(0, 0, 0).tex(0, 0).endVertex();
        buffer.pos(1, 0, 0).tex(1, 0).endVertex();
        buffer.pos(1, 1, 0).tex(1, 1).endVertex();
        buffer.pos(0, 1, 0).tex(0, 1).endVertex();
        Tessellator.getInstance().draw();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(GL11.GL_PROJECTION);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
    }
}

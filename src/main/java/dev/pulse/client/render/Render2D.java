package dev.pulse.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Pulse drawing primitives in the current GUI coordinate space. Main thread only.
 * Falls back to plain rectangles when the GPU cannot run the shape shader.
 */
public final class Render2D {
    private static final float[] VERTICAL = {0, 1};
    private static final float[] HORIZONTAL = {1, 0};
    private static final float[] NONE = {0, 0};

    private static ShaderProgram shape;
    private static ShaderProgram backdrop;
    private static boolean initialised;
    private static float pixelScale = 1;
    private static final Deque<float[]> clips = new ArrayDeque<>();
    private static float originX;
    private static float originY;

    private Render2D() { }

    /** Physical pixels per drawing unit; fonts rasterise at this scale so they stay sharp. */
    public static float pixelScale() { return pixelScale; }

    public static void setPixelScale(float scale) { pixelScale = scale; }

    /** Offset, in units of the unscaled canvas, that translated drawing adds to clip rectangles. */
    public static void setClipOrigin(float x, float y) {
        originX = x;
        originY = y;
    }

    public static void rect(float x, float y, float w, float h, int argb) { rounded(x, y, w, h, 0, argb); }

    public static void rounded(float x, float y, float w, float h, float radius, int argb) {
        shape(x, y, w, h, radius, 0, 0, argb, argb, NONE);
    }

    public static void horizontalGradient(float x, float y, float w, float h, float radius, int left, int right) {
        shape(x, y, w, h, radius, 0, 0, left, right, HORIZONTAL);
    }

    public static void verticalGradient(float x, float y, float w, float h, float radius, int top, int bottom) {
        shape(x, y, w, h, radius, 0, 0, top, bottom, VERTICAL);
    }

    public static void outline(float x, float y, float w, float h, float radius, float thickness, int argb) {
        shape(x, y, w, h, radius, thickness, 0, argb, argb, NONE);
    }

    public static void outlineGradient(float x, float y, float w, float h, float radius, float thickness, int left, int right) {
        shape(x, y, w, h, radius, thickness, 0, left, right, HORIZONTAL);
    }

    public static void shadow(float x, float y, float w, float h, float radius, float spread, int argb) {
        if (shape() != null) shape(x, y, w, h, radius, 0, spread, argb, argb, NONE);
    }

    public static void circle(float cx, float cy, float r, int argb) { rounded(cx - r, cy - r, r * 2, r * 2, r, argb); }

    /** A line with round caps. */
    public static void line(float x1, float y1, float x2, float y2, float thickness, int argb) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x1, y1, 0);
        GlStateManager.rotate((float) Math.toDegrees(Math.atan2(dy, dx)), 0, 0, 1);
        // Screen-space derivatives in the shader assume unrotated quads, so draw rotated lines as geometry.
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer wr = tessellator.getWorldRenderer();
        float feather = 0.5f / pixelScale;
        float half = thickness / 2;
        band(wr, tessellator, length, -half - feather, -half + feather, Colors.alpha(argb, 0), argb);
        band(wr, tessellator, length, -half + feather, half - feather, argb, argb);
        band(wr, tessellator, length, half - feather, half + feather, argb, Colors.alpha(argb, 0));
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private static void band(WorldRenderer wr, Tessellator tessellator, float length, float y1, float y2, int c1, int c2) {
        if (y2 <= y1) return;
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        vertex(wr, 0, y1, c1);
        vertex(wr, 0, y2, c2);
        vertex(wr, length, y2, c2);
        vertex(wr, length, y1, c1);
        tessellator.draw();
    }

    private static void vertex(WorldRenderer wr, float x, float y, int argb) {
        wr.pos(x, y, 0).color(argb >> 16 & 255, argb >> 8 & 255, argb & 255, argb >>> 24).endVertex();
    }

    /** Draws a whole texture; alpha in 0..1. */
    public static void image(int texture, float x, float y, float w, float h, float alpha) {
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(1, 1, 1, alpha);
        GlStateManager.bindTexture(texture);
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        wr.pos(x, y + h, 0).tex(0, 1).endVertex();
        wr.pos(x + w, y + h, 0).tex(1, 1).endVertex();
        wr.pos(x + w, y, 0).tex(1, 0).endVertex();
        wr.pos(x, y, 0).tex(0, 0).endVertex();
        Tessellator.getInstance().draw();
        GlStateManager.color(1, 1, 1, 1);
    }

    /** Heartbeat mark, the Pulse logo, fitted into a square of the given size. */
    public static void logo(float x, float y, float size) {
        shadow(x, y, size, size, size * 0.28f, size * 0.35f, Colors.alpha(Theme.primary(), 0.45));
        horizontalGradient(x, y, size, size, size * 0.28f, Theme.primary(), Theme.secondary());
        pulseLine(x + size * 0.16f, y + size * 0.5f, size * 0.68f, size * 0.52f, size * 0.085f, 0xFFFFFFFF, 0xFFFFFFFF, 1);
    }

    private static final float[][] BEAT = {{0, 0}, {0.24f, 0}, {0.36f, -0.42f}, {0.54f, 0.5f}, {0.68f, -0.16f}, {0.76f, 0}, {1, 0}};

    /** The heartbeat polyline; progress in 0..1 reveals it from left to right. */
    public static void pulseLine(float x, float cy, float w, float h, float thickness, int from, int to, float progress) {
        for (int i = 1; i < BEAT.length; i++) {
            float[] a = BEAT[i - 1];
            float[] b = BEAT[i];
            if (a[0] >= progress) return;
            float t = Math.min(1, (progress - a[0]) / (b[0] - a[0]));
            float ex = a[0] + (b[0] - a[0]) * t;
            float ey = a[1] + (b[1] - a[1]) * t;
            int color = Colors.mix(from, to, (a[0] + ex) / 2);
            line(x + a[0] * w, cy + a[1] * h, x + ex * w, cy + ey * h, thickness, color);
            circle(x + ex * w, cy + ey * h, thickness / 2, color);
        }
    }

    public static void backdrop(float w, float h, float seconds) {
        if (shape() == null || backdrop == null) {
            Gui.drawRect(0, 0, (int) Math.ceil(w), (int) Math.ceil(h), Theme.BACKGROUND);
            return;
        }
        int previous = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        backdrop.use();
        backdrop.set("size", w, h);
        backdrop.set("time", seconds);
        backdrop.setColor("first", Theme.primaryShade(0xFF6B29F2));
        backdrop.setColor("second", Theme.secondaryShade(0xFF0DB8EB));
        quad(0, 0, w, h, 0, 0, 1, 1);
        GL20.glUseProgram(previous);
    }

    /** Restricts drawing to a rectangle, intersected with any enclosing clip. */
    public static void pushClip(float x, float y, float w, float h) {
        float[] next = {x + originX, y + originY, x + originX + w, y + originY + h};
        float[] outer = clips.peek();
        if (outer != null) {
            next[0] = Math.max(next[0], outer[0]);
            next[1] = Math.max(next[1], outer[1]);
            next[2] = Math.min(next[2], outer[2]);
            next[3] = Math.min(next[3], outer[3]);
        }
        clips.push(next);
        applyClip(next);
    }

    public static void popClip() {
        clips.pop();
        float[] outer = clips.peek();
        if (outer == null) GL11.glDisable(GL11.GL_SCISSOR_TEST);
        else applyClip(outer);
    }

    /** Drops clips left behind by an exception so they cannot affect later frames. */
    public static void resetClip() {
        clips.clear();
        originX = originY = 0;
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    private static void applyClip(float[] c) {
        int x = Math.round(c[0] * pixelScale);
        int top = Math.round(c[1] * pixelScale);
        int right = Math.round(c[2] * pixelScale);
        int bottom = Math.round(c[3] * pixelScale);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x, Minecraft.getMinecraft().displayHeight - bottom, Math.max(0, right - x), Math.max(0, bottom - top));
    }

    private static void shape(float x, float y, float w, float h, float radius, float stroke, float softness, int a, int b, float[] gradient) {
        if (w <= 0 || h <= 0 || (a >>> 24) + (b >>> 24) == 0) return;
        ShaderProgram program = shape();
        if (program == null) {
            fallback(x, y, w, h, stroke, a);
            return;
        }
        int previous = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        program.use();
        float hw = w / 2;
        float hh = h / 2;
        program.set("halfSize", hw, hh);
        program.set("gradient", gradient[0], gradient[1]);
        program.setColor("colorA", a);
        program.setColor("colorB", b);
        program.set("radius", Math.min(radius, Math.min(hw, hh)));
        program.set("stroke", stroke);
        program.set("softness", softness);
        float pad = softness + 1 / pixelScale;
        quad(x - pad, y - pad, x + w + pad, y + h + pad, -hw - pad, -hh - pad, hw + pad, hh + pad);
        GL20.glUseProgram(previous);
    }

    private static void quad(float x1, float y1, float x2, float y2, float u1, float v1, float u2, float v2) {
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableAlpha();
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer wr = tessellator.getWorldRenderer();
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        wr.pos(x1, y2, 0).tex(u1, v2).endVertex();
        wr.pos(x2, y2, 0).tex(u2, v2).endVertex();
        wr.pos(x2, y1, 0).tex(u2, v1).endVertex();
        wr.pos(x1, y1, 0).tex(u1, v1).endVertex();
        tessellator.draw();
        GlStateManager.enableAlpha();
    }

    private static void fallback(float x, float y, float w, float h, float stroke, int argb) {
        int x1 = Math.round(x);
        int y1 = Math.round(y);
        int x2 = Math.round(x + w);
        int y2 = Math.round(y + h);
        if (stroke <= 0) {
            Gui.drawRect(x1, y1, x2, y2, argb);
        } else {
            Gui.drawRect(x1, y1, x2, y1 + 1, argb);
            Gui.drawRect(x1, y2 - 1, x2, y2, argb);
            Gui.drawRect(x1, y1 + 1, x1 + 1, y2 - 1, argb);
            Gui.drawRect(x2 - 1, y1 + 1, x2, y2 - 1, argb);
        }
        GlStateManager.enableBlend();
    }

    private static ShaderProgram shape() {
        if (!initialised) {
            initialised = true;
            if (OpenGlHelper.areShadersSupported()) {
                try {
                    shape = new ShaderProgram("shape.vert", "shape.frag");
                    backdrop = new ShaderProgram("shape.vert", "backdrop.frag");
                } catch (IOException e) {
                    LogManager.getLogger("Pulse/Render").error("Shaders unavailable, using plain rectangles", e);
                }
            }
        }
        return shape;
    }
}

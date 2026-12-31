package dev.pulse.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.texture.AbstractTexture;

/**
 * Pulse drawing primitives in the current GUI coordinate space, between Gfx.with. Main thread only.
 * Shapes are geometry with edges that fade over one physical pixel, so they work with every renderer mod.
 */
public final class Render2D {
    private static final int SHADOW_STEPS = 6;
    private static final float[][] BEAT = {{0, 0}, {0.24f, 0}, {0.36f, -0.42f}, {0.54f, 0.5f}, {0.68f, -0.16f}, {0.76f, 0}, {1, 0}};

    private enum Gradient { NONE, HORIZONTAL, VERTICAL }

    private static float pixelScale = 1;
    private static int clips;

    private Render2D() { }

    /** Physical pixels per drawing unit; fonts rasterise at this scale so they stay sharp. */
    public static float pixelScale() { return pixelScale; }

    public static void setPixelScale(float scale) { pixelScale = scale; }

    public static void rect(float x, float y, float w, float h, int argb) { rounded(x, y, w, h, 0, argb); }

    public static void rounded(float x, float y, float w, float h, float radius, int argb) { fill(x, y, w, h, radius, argb, argb, Gradient.NONE); }

    public static void horizontalGradient(float x, float y, float w, float h, float radius, int left, int right) { fill(x, y, w, h, radius, left, right, Gradient.HORIZONTAL); }

    public static void verticalGradient(float x, float y, float w, float h, float radius, int top, int bottom) { fill(x, y, w, h, radius, top, bottom, Gradient.VERTICAL); }

    public static void outline(float x, float y, float w, float h, float radius, float thickness, int argb) { outlineGradient(x, y, w, h, radius, thickness, argb, argb); }

    public static void circle(float cx, float cy, float r, int argb) { rounded(cx - r, cy - r, r * 2, r * 2, r, argb); }

    private static void fill(float x, float y, float w, float h, float radius, int a, int b, Gradient gradient) {
        if (w <= 0 || h <= 0 || (a >>> 24) + (b >>> 24) == 0) return;
        Contour shape = new Contour(x, y, w, h, radius, a, b, gradient);
        float feather = Math.min(0.5f / pixelScale, Math.min(w, h) / 2);
        Mesh mesh = new Mesh(null);
        shape.interior(mesh, -feather, 1);
        shape.ring(mesh, -feather, 1, feather, 0);
        mesh.submit();
    }

    public static void outlineGradient(float x, float y, float w, float h, float radius, float thickness, int left, int right) {
        if (w <= 0 || h <= 0 || thickness <= 0 || (left >>> 24) + (right >>> 24) == 0) return;
        Contour shape = new Contour(x, y, w, h, radius, left, right, Gradient.HORIZONTAL);
        float feather = 0.5f / pixelScale;
        // Lines thinner than a pixel become fainter instead of thinner.
        float strength = Math.min(1, thickness / (feather * 2));
        float line = Math.max(thickness, feather * 2);
        Mesh mesh = new Mesh(null);
        shape.ring(mesh, feather, 0, -feather, strength);
        if (line > feather * 2) shape.ring(mesh, -feather, strength, feather - line, strength);
        shape.ring(mesh, feather - line, strength, -feather - line, 0);
        mesh.submit();
    }

    public static void shadow(float x, float y, float w, float h, float radius, float spread, int argb) {
        if (w <= 0 || h <= 0 || spread <= 0 || argb >>> 24 == 0) return;
        Contour shape = new Contour(x, y, w, h, radius, argb, argb, Gradient.NONE);
        float inner = -Math.min(spread, Math.min(w, h) / 2);
        Mesh mesh = new Mesh(null);
        shape.interior(mesh, inner, falloff(inner, spread));
        float from = inner;
        for (int i = 1; i <= SHADOW_STEPS; i++) {
            float to = inner + (spread - inner) * i / SHADOW_STEPS;
            shape.ring(mesh, from, falloff(from, spread), to, falloff(to, spread));
            from = to;
        }
        mesh.submit();
    }

    static float falloff(float distance, float spread) {
        float t = Math.max(0, Math.min(1, (distance + spread) / (2 * spread)));
        float visible = 1 - t * t * (3 - 2 * t);
        return visible * visible;
    }

    /** A rounded rectangle that can grow and shrink; every version has the same number of points. */
    private static final class Contour {
        private final float cx;
        private final float cy;
        private final float hw;
        private final float hh;
        private final float radius;
        private final int from;
        private final int to;
        private final Gradient gradient;
        private final int steps;

        Contour(float x, float y, float w, float h, float radius, int from, int to, Gradient gradient) {
            this.hw = w / 2;
            this.hh = h / 2;
            this.cx = x + hw;
            this.cy = y + hh;
            this.radius = Math.max(0, Math.min(radius, Math.min(hw, hh)));
            this.from = from;
            this.to = to;
            this.gradient = gradient;
            this.steps = this.radius == 0 ? 0 : Math.max(2, Math.min(16, Math.round((float) Math.sqrt(this.radius * pixelScale) * 2)));
        }

        private int points() { return (steps + 1) * 4; }

        /** Coordinates of point i, clockwise from the right end of the upper right corner, for a shape grown by the given distance. */
        private float[] contour(float grow) {
            float halfW = Math.max(0, hw + grow);
            float halfH = Math.max(0, hh + grow);
            float r = steps == 0 ? 0 : Math.max(0, Math.min(radius + grow, Math.min(halfW, halfH)));
            float[] result = new float[points() * 2];
            int at = 0;
            for (int corner = 0; corner < 4; corner++) {
                float sx = corner == 0 || corner == 3 ? 1 : -1;
                float sy = corner < 2 ? 1 : -1;
                for (int i = 0; i <= steps; i++) {
                    double angle = Math.PI / 2 * (corner + (steps == 0 ? 0 : i / (double) steps));
                    result[at++] = cx + sx * (halfW - r) + r * (float) Math.cos(angle);
                    result[at++] = cy + sy * (halfH - r) + r * (float) Math.sin(angle);
                }
            }
            return result;
        }

        private int color(float x, float y, float alpha) {
            float t = gradient == Gradient.NONE ? 0 : gradient == Gradient.HORIZONTAL ? (x - cx + hw) / (2 * hw) : (y - cy + hh) / (2 * hh);
            return Colors.alpha(gradient == Gradient.NONE ? from : Colors.mix(from, to, Math.max(0, Math.min(1, t))), alpha);
        }

        void interior(Mesh mesh, float grow, float alpha) {
            float[] p = contour(grow);
            int n = points();
            int middle = color(cx, cy, alpha);
            for (int i = 0; i < n; i += 2) {
                int a = i * 2;
                int b = (i + 1) % n * 2;
                int c = (i + 2) % n * 2;
                mesh.quad(cx, cy, middle, p[a], p[a + 1], color(p[a], p[a + 1], alpha), p[b], p[b + 1], color(p[b], p[b + 1], alpha), p[c], p[c + 1], color(p[c], p[c + 1], alpha));
            }
        }

        void ring(Mesh mesh, float growA, float alphaA, float growB, float alphaB) {
            float[] p = contour(growA);
            float[] q = contour(growB);
            int n = points();
            for (int i = 0; i < n; i++) {
                int a = i * 2;
                int b = (i + 1) % n * 2;
                mesh.quad(p[a], p[a + 1], color(p[a], p[a + 1], alphaA), p[b], p[b + 1], color(p[b], p[b + 1], alphaA),
                        q[b], q[b + 1], color(q[b], q[b + 1], alphaB), q[a], q[a + 1], color(q[a], q[a + 1], alphaB));
            }
        }
    }

    /** A straight line with soft edges. */
    public static void line(float x1, float y1, float x2, float y2, float thickness, int argb) {
        float length = (float) Math.hypot(x2 - x1, y2 - y1);
        if (length == 0) return;
        float nx = -(y2 - y1) / length;
        float ny = (x2 - x1) / length;
        float feather = 0.5f / pixelScale;
        float inner = Math.max(0, thickness / 2 - feather);
        float outer = thickness / 2 + feather;
        int clear = Colors.alpha(argb, 0);
        Mesh mesh = new Mesh(null);
        band(mesh, x1, y1, x2, y2, nx, ny, -outer, clear, -inner, argb);
        if (inner > 0) band(mesh, x1, y1, x2, y2, nx, ny, -inner, argb, inner, argb);
        band(mesh, x1, y1, x2, y2, nx, ny, inner, argb, outer, clear);
        mesh.submit();
    }

    private static void band(Mesh mesh, float x1, float y1, float x2, float y2, float nx, float ny, float a, int colorA, float b, int colorB) {
        mesh.quad(x1 + nx * a, y1 + ny * a, colorA, x2 + nx * a, y2 + ny * a, colorA, x2 + nx * b, y2 + ny * b, colorB, x1 + nx * b, y1 + ny * b, colorB);
    }

    /** Draws a whole texture; alpha in 0..1. */
    public static void image(AbstractTexture texture, float x, float y, float w, float h, float alpha) {
        Mesh mesh = new Mesh(smooth(texture));
        mesh.image(x, y, x + w, y + h, 0, 0, 1, 1, Colors.alpha(0xFFFFFFFF, alpha));
        mesh.submit();
    }

    static TextureSetup smooth(AbstractTexture texture) {
        return TextureSetup.singleTexture(texture.getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
    }

    /** Heartbeat mark, the Pulse logo, fitted into a square of the given size. */
    public static void logo(float x, float y, float size) {
        shadow(x, y, size, size, size * 0.28f, size * 0.35f, Colors.alpha(Theme.primary(), 0.45));
        horizontalGradient(x, y, size, size, size * 0.28f, Theme.primary(), Theme.secondary());
        pulseLine(x + size * 0.16f, y + size * 0.5f, size * 0.68f, size * 0.52f, size * 0.085f, 0xFFFFFFFF, 0xFFFFFFFF, 1);
    }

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

    /** Animated backdrop of the main menu: charcoal with drifting light in the accent colours and a faint grid. */
    public static void backdrop(float w, float h, float seconds) {
        verticalGradient(-1, -1, w + 2, h + 2, 0, 0xFF090A0D, 0xFF050507);
        glow(w * (0.20f + 0.06f * (float) Math.sin(seconds * 0.21)), h * (0.22f + 0.07f * (float) Math.cos(seconds * 0.17)), h * 0.95f, Theme.primaryShade(0xFF7A34FF), 0.26f);
        glow(w * (0.84f + 0.05f * (float) Math.cos(seconds * 0.16)), h * (0.80f + 0.08f * (float) Math.sin(seconds * 0.23)), h * 0.9f, Theme.secondaryShade(0xFF0DB8EB), 0.19f);
        float cell = h / 18;
        for (float x = cell / 2; x < w; x += cell) rect(x, 0, 0.5f, h, 0x06A0B0FF);
        for (float y = cell / 2; y < h; y += cell) rect(0, y, w, 0.5f, 0x06A0B0FF);
    }

    private static void glow(float cx, float cy, float radius, int rgb, float strength) {
        int rings = 24;
        int sides = 48;
        Mesh mesh = new Mesh(null);
        for (int ring = 0; ring < rings; ring++) {
            float inner = ring / (float) rings;
            float outer = (ring + 1) / (float) rings;
            int innerColor = Colors.alpha(0xFF000000 | rgb, glowAt(inner) * strength);
            int outerColor = Colors.alpha(0xFF000000 | rgb, glowAt(outer) * strength);
            for (int side = 0; side < sides; side++) {
                double a = Math.PI * 2 * side / sides;
                double b = Math.PI * 2 * (side + 1) / sides;
                float ax = (float) Math.cos(a) * radius;
                float ay = (float) Math.sin(a) * radius;
                float bx = (float) Math.cos(b) * radius;
                float by = (float) Math.sin(b) * radius;
                mesh.quad(cx + ax * inner, cy + ay * inner, innerColor, cx + bx * inner, cy + by * inner, innerColor,
                        cx + bx * outer, cy + by * outer, outerColor, cx + ax * outer, cy + ay * outer, outerColor);
            }
        }
        mesh.submit();
    }

    private static float glowAt(float distance) { return Math.max(0, (float) Math.exp(-distance * distance * 5) - (float) Math.exp(-5)); }

    /** Restricts drawing to a rectangle, intersected with any enclosing clip. */
    public static void pushClip(float x, float y, float w, float h) {
        Gfx.graphics().enableScissor((int) Math.floor(x), (int) Math.floor(y), (int) Math.ceil(x + w), (int) Math.ceil(y + h));
        clips++;
    }

    public static void popClip() {
        Gfx.graphics().disableScissor();
        clips--;
    }

    /** Drops clips left behind by an exception so they cannot affect later drawing. */
    public static void resetClip() { while (clips > 0) popClip(); }
}

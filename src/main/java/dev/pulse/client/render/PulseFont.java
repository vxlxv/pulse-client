package dev.pulse.client.render;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** TrueType text, rasterised on demand at the exact pixel size it is shown at. Sizes are in drawing units. */
public final class PulseFont {
    private static final int ATLAS = 1024;
    private static final int PAD = 2;
    private static final int MAX_FACES = 16;
    private static final FontRenderContext CONTEXT = new FontRenderContext(null, true, true);

    private final Font base;
    private final Font fallback;
    private final Map<Integer, Face> faces = new LinkedHashMap<Integer, Face>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<Integer, Face> eldest) {
            if (size() <= MAX_FACES) return false;
            eldest.getValue().dispose();
            return true;
        }
    };

    PulseFont(String resource) {
        Font loaded;
        try (InputStream in = PulseFont.class.getResourceAsStream("/assets/pulse/fonts/" + resource)) {
            loaded = Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (Exception e) {
            org.apache.logging.log4j.LogManager.getLogger("Pulse/Render").error("Could not load font {}", resource, e);
            loaded = new Font(Font.SANS_SERIF, Font.PLAIN, 1);
        }
        this.base = loaded;
        this.fallback = new Font(Font.SANS_SERIF, Font.PLAIN, 1);
    }

    /** Draws text with y as the top of the line; returns its width. */
    public float draw(String text, float x, float y, float size, int argb) {
        Face face = face(size);
        float unit = size / face.pixels;
        // Align to physical pixels, otherwise linear filtering blurs the glyphs.
        float scale = Render2D.pixelScale();
        float penX = Math.round(x * scale) / scale;
        float penY = Math.round(y * scale) / scale;
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableAlpha();
        for (int i = 0; i < text.length(); ) { // upload first: uploads must not happen mid-batch
            int code = text.codePointAt(i);
            face.glyph(code);
            i += Character.charCount(code);
        }
        GlStateManager.bindTexture(face.texture);
        int a = argb >>> 24;
        int r = argb >> 16 & 255;
        int g = argb >> 8 & 255;
        int b = argb & 255;
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer wr = tessellator.getWorldRenderer();
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
        float start = penX;
        for (int i = 0; i < text.length(); ) {
            int code = text.codePointAt(i);
            Glyph glyph = face.glyph(code);
            if (glyph.w > 0) {
                float x1 = penX - PAD * unit;
                float y1 = penY;
                float x2 = x1 + glyph.w * unit;
                float y2 = y1 + glyph.h * unit;
                float u1 = glyph.x / (float) ATLAS;
                float v1 = glyph.y / (float) ATLAS;
                float u2 = (glyph.x + glyph.w) / (float) ATLAS;
                float v2 = (glyph.y + glyph.h) / (float) ATLAS;
                wr.pos(x1, y2, 0).tex(u1, v2).color(r, g, b, a).endVertex();
                wr.pos(x2, y2, 0).tex(u2, v2).color(r, g, b, a).endVertex();
                wr.pos(x2, y1, 0).tex(u2, v1).color(r, g, b, a).endVertex();
                wr.pos(x1, y1, 0).tex(u1, v1).color(r, g, b, a).endVertex();
            }
            penX += glyph.advance * unit;
            i += Character.charCount(code);
        }
        tessellator.draw();
        GlStateManager.enableAlpha();
        GlStateManager.color(1, 1, 1, 1);
        return penX - start;
    }

    public void drawCentered(String text, float centerX, float y, float size, int argb) {
        draw(text, centerX - width(text, size) / 2, y, size, argb);
    }

    public void drawRight(String text, float right, float y, float size, int argb) {
        draw(text, right - width(text, size), y, size, argb);
    }

    public float width(String text, float size) {
        Face face = face(size);
        float width = 0;
        for (int i = 0; i < text.length(); ) {
            int code = text.codePointAt(i);
            width += face.glyph(code).advance;
            i += Character.charCount(code);
        }
        return width * size / face.pixels;
    }

    /** Height of one line, from the top passed to draw(). */
    public float height(float size) {
        Face face = face(size);
        return face.lineHeight * size / face.pixels;
    }

    /** Shortens text with an ellipsis so that it fits. */
    public String trim(String text, float size, float maxWidth) {
        if (width(text, size) <= maxWidth) return text;
        int end = text.length();
        while (end > 0 && width(text.substring(0, end) + "\u2026", size) > maxWidth) end--;
        return text.substring(0, end) + "\u2026";
    }

    private Face face(float size) {
        int pixels = Math.max(6, Math.min(160, Math.round(size * Render2D.pixelScale())));
        return faces.computeIfAbsent(pixels, Face::new);
    }

    private static final class Glyph {
        int x, y, w, h;
        float advance;
    }

    private final class Face {
        final int pixels;
        final Font font;
        final Font fallbackFont;
        final int texture;
        final int ascent;
        final int lineHeight;
        final Map<Integer, Glyph> glyphs = new HashMap<>();
        int nextX = 1;
        int nextY = 1;
        int rowHeight;

        Face(int pixels) {
            this.pixels = pixels;
            this.font = base.deriveFont((float) pixels);
            this.fallbackFont = fallback.deriveFont((float) pixels);
            java.awt.font.LineMetrics metrics = font.getLineMetrics("Ag", CONTEXT);
            this.ascent = (int) Math.ceil(metrics.getAscent());
            this.lineHeight = ascent + (int) Math.ceil(metrics.getDescent());
            this.texture = GL11.glGenTextures();
            GlStateManager.bindTexture(texture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            clear();
        }

        private void clear() {
            unpack();
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, ATLAS, ATLAS, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE,
                    BufferUtils.createByteBuffer(ATLAS * ATLAS * 4));
        }

        private void unpack() {
            GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH, 0);
            GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS, 0);
            GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS, 0);
            GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 4);
        }

        Glyph glyph(int code) {
            Glyph glyph = glyphs.get(code);
            if (glyph == null) {
                glyph = rasterise(code);
                glyphs.put(code, glyph);
            }
            return glyph;
        }

        private Glyph rasterise(int code) {
            Glyph glyph = new Glyph();
            Font used = font.canDisplay(code) ? font : fallbackFont;
            GlyphVector vector = used.createGlyphVector(CONTEXT, new String(Character.toChars(code)));
            glyph.advance = vector.getGlyphMetrics(0).getAdvanceX();
            int w = (int) Math.ceil(Math.max(glyph.advance, vector.getVisualBounds().getMaxX())) + PAD * 2;
            int h = lineHeight + PAD;
            if (vector.getVisualBounds().isEmpty()) return glyph;
            if (nextX + w >= ATLAS) {
                nextX = 1;
                nextY += rowHeight + 1;
                rowHeight = 0;
            }
            if (nextY + h >= ATLAS) return glyph; // atlas full: only reachable with thousands of distinct characters
            BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.setColor(Color.WHITE);
            g.fill(vector.getOutline(PAD, ascent));
            g.dispose();
            ByteBuffer data = BufferUtils.createByteBuffer(w * h * 4);
            for (int argb : image.getRGB(0, 0, w, h, null, 0, w)) {
                data.put((byte) 255).put((byte) 255).put((byte) 255).put((byte) (argb >>> 24));
            }
            data.flip();
            GlStateManager.bindTexture(texture);
            unpack();
            GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, nextX, nextY, w, h, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, data);
            glyph.x = nextX;
            glyph.y = nextY;
            glyph.w = w;
            glyph.h = h;
            nextX += w + 1;
            rowHeight = Math.max(rowHeight, h);
            return glyph;
        }

        void dispose() { GlStateManager.deleteTexture(texture); }
    }
}

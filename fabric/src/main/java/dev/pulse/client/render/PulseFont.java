package dev.pulse.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.apache.logging.log4j.LogManager;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** TrueType text, rasterised on demand at the exact pixel size it is shown at. Sizes are in drawing units. */
public final class PulseFont {
    private static final int ATLAS = 1024;
    private static final int PAD = 2;
    private static final int MAX_FACES = 16;
    private static final FontRenderContext CONTEXT = new FontRenderContext(null, true, true);
    private static final List<DynamicTexture> RETIRED = new ArrayList<>();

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
            LogManager.getLogger("Pulse/Render").error("Could not load font {}", resource, e);
            loaded = new Font(Font.SANS_SERIF, Font.PLAIN, 1);
        }
        this.base = loaded;
        this.fallback = new Font(Font.SANS_SERIF, Font.PLAIN, 1);
    }

    /** Called between frames. */
    public static void releaseRetired() {
        RETIRED.forEach(DynamicTexture::close);
        RETIRED.clear();
    }

    /** Draws text with y as the top of the line; returns its width. */
    public float draw(String text, float x, float y, float size, int argb) {
        Face face = face(size);
        float unit = size / face.pixels;
        // Align to physical pixels, otherwise linear filtering blurs the glyphs.
        float scale = Render2D.pixelScale();
        float penX = Math.round(x * scale) / scale;
        float penY = Math.round(y * scale) / scale;
        for (int i = 0; i < text.length(); ) { // glyphs must be in the texture before the quads refer to it
            int code = text.codePointAt(i);
            face.glyph(code);
            i += Character.charCount(code);
        }
        face.upload();
        Mesh mesh = new Mesh(Render2D.smooth(face.texture));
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
                mesh.image(x1, y1, x2, y2, u1, v1, u2, v2, argb);
            }
            penX += glyph.advance * unit;
            i += Character.charCount(code);
        }
        mesh.submit();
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
        final DynamicTexture texture;
        private boolean changed = true;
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
            this.texture = new DynamicTexture("Pulse font", ATLAS, ATLAS, true);
        }

        void upload() {
            if (changed) texture.upload();
            changed = false;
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
            NativeImage pixels = texture.getPixels();
            for (int py = 0; py < h; py++) {
                for (int px = 0; px < w; px++) pixels.setPixel(nextX + px, nextY + py, image.getRGB(px, py) | 0xFFFFFF);
            }
            changed = true;
            glyph.x = nextX;
            glyph.y = nextY;
            glyph.w = w;
            glyph.h = h;
            nextX += w + 1;
            rowHeight = Math.max(rowHeight, h);
            return glyph;
        }

        /** Text collected for this frame may still use the texture, so it is released after the frame. */
        void dispose() { RETIRED.add(texture); }
    }
}

package dev.pulse.client.modules.cosmetics;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.Random;

/** Paints the capes and bandanas. Everything is drawn here, so there are no picture files. Units are pixels of a 64x32 skin. */
public final class CosmeticArt {
    /** The first design of each list uses the colours from the settings. */
    public static final String CUSTOM = "Custom";
    public static final String[] CAPES = {CUSTOM, "Aurora", "Sunset", "Starry Night", "Ocean", "Sakura", "Lava", "Frost", "Circuit", "Checkers", "Royal", "Forest"};
    public static final String[] BANDANAS = {CUSTOM, "Classic Red", "Classic Blue", "Midnight", "Dots", "Stripes", "Checkers", "Flames", "Stars", "Camo", "Sakura", "Waves"};

    private static final int SCALE = 8;
    private static final float CAPE_W = 10;
    private static final float CAPE_H = 16;
    /** Around the head once: right side, front, left side, back. */
    private static final float BAND_W = 32;
    private static final float[][] BEAT = {{0, 0}, {.24f, 0}, {.36f, -.42f}, {.54f, .5f}, {.68f, -.16f}, {.76f, 0}, {1, 0}};

    private CosmeticArt() { }

    /** Vanilla layout: outside at 1..11, inside at 12..22, both 1..17 down, edges around them. */
    public static BufferedImage cape(String design, int top, int bottom, boolean emblem) {
        BufferedImage image = new BufferedImage(64 * SCALE, 32 * SCALE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(image);
        g.translate(0, 1);
        int[] edge = capeBase(design, top, bottom);
        gradient(g, edge, 0, -1, 22, CAPE_H + 1, CAPE_H);
        g.translate(1, 0);
        g.clip(new Rectangle2D.Float(0, 0, CAPE_W, CAPE_H));
        paintCape(g, design, edge, emblem);
        g.dispose();
        return image;
    }

    /** Only the side others see, for the menu. */
    public static BufferedImage capePreview(String design, int top, int bottom, boolean emblem) {
        return cape(design, top, bottom, emblem).getSubimage(SCALE, SCALE, (int) CAPE_W * SCALE, (int) CAPE_H * SCALE);
    }

    /** Layout: band around the head at 0,8 (2 high), cloth over the face at 0,18 (3 high, below the eyes), knot at 32,0, end at 40,0. */
    public static BufferedImage bandana(String design, int first, int second) {
        BufferedImage image = new BufferedImage(64 * SCALE, 32 * SCALE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(image);
        cloth(g, design, first, second, 0, 8, BAND_W, 2);
        cloth(g, design, first, second, 0, 18, BAND_W, 3);
        cloth(g, design, first, second, 32, 0, 6, 3);
        cloth(g, design, first, second, 40, 0, 6, 6);
        g.dispose();
        return image;
    }

    /** A piece of the cloth, for the menu. */
    public static BufferedImage bandanaPreview(String design, int first, int second) {
        BufferedImage image = new BufferedImage(8 * SCALE, 4 * SCALE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(image);
        cloth(g, design, first, second, 0, 0, 8, 4);
        g.dispose();
        return image;
    }

    private static Graphics2D graphics(BufferedImage image) {
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.scale(SCALE, SCALE);
        return g;
    }

    private static int[] capeBase(String design, int top, int bottom) {
        switch (design) {
            case "Aurora": return new int[] {0x07122B, 0x0B2A3F, 0x0A1A30};
            case "Sunset": return new int[] {0x3B1D60, 0xC2416B, 0xF99B4A};
            case "Starry Night": return new int[] {0x070B24, 0x1B1F55, 0x3A2A6E};
            case "Ocean": return new int[] {0x8FE3F2, 0x1E8FC0, 0x0A3A6B};
            case "Sakura": return new int[] {0xFFE4EC, 0xF9B9CC, 0xEE8FB0};
            case "Lava": return new int[] {0x1A0D0D, 0x33100B, 0x5A1408};
            case "Frost": return new int[] {0xEAF8FF, 0xA9D9F2, 0x5F9FD0};
            case "Circuit": return new int[] {0x07211C, 0x0A2F27, 0x06201B};
            case "Checkers": return new int[] {0x1B1B22, 0x1B1B22};
            case "Royal": return new int[] {0x5A1030, 0x7D1538, 0x4A0C26};
            case "Forest": return new int[] {0xCFE8C6, 0x6FAE7C, 0x1F5038};
            default: return new int[] {top, bottom};
        }
    }

    private static void paintCape(Graphics2D g, String design, int[] base, boolean emblem) {
        Random random = new Random(design.hashCode());
        switch (design) {
            case "Aurora":
                stars(g, random, 26, CAPE_W, 9, 0.12f);
                for (int i = 0; i < 3; i++) {
                    int color = new int[] {0x34F5A4, 0x2BD9E8, 0xA66BFF}[i];
                    Path2D ribbon = wave(CAPE_W, 5 + i * 2.6f, 1.1f, 7 + i, i * 2);
                    for (int glow = 5; glow > 0; glow--) stroke(g, ribbon, glow * 0.55f, alpha(color, 45));
                    stroke(g, ribbon, 0.25f, alpha(color, 230));
                }
                break;
            case "Sunset":
                fill(g, circle(5, 9.5f, 2.7f), 0xFFFFD98A);
                for (int i = 0; i < 3; i++) fill(g, new Rectangle2D.Float(2, 9.9f + i * 0.85f, 6, 0.22f + i * 0.1f), 0xFFE2705C);
                hills(g, 13.2f, 0.9f, 6, 0, 0xFF56234F);
                hills(g, 14.4f, 0.7f, 4.5f, 2, 0xFF2B1236);
                break;
            case "Starry Night":
                stars(g, random, 60, CAPE_W, CAPE_H, 0.14f);
                Path2D moon = new Path2D.Float(circle(6.6f, 4, 1.9f));
                java.awt.geom.Area crescent = new java.awt.geom.Area(moon);
                crescent.subtract(new java.awt.geom.Area(circle(5.8f, 3.5f, 1.7f)));
                fill(g, crescent, 0xFFFFF0C2);
                for (float[] p : new float[][] {{2.2f, 6.5f, .7f}, {7.6f, 10, .55f}, {3.4f, 12.6f, .5f}}) fill(g, star(p[0], p[1], p[2], 4, 0.28f), 0xFFFFFFFF);
                break;
            case "Ocean":
                for (int i = 0; i < 6; i++) {
                    Path2D water = wave(CAPE_W, 5 + i * 2.1f, 0.5f, 5, i * 1.9f);
                    water.lineTo(CAPE_W, CAPE_H);
                    water.lineTo(0, CAPE_H);
                    water.closePath();
                    fill(g, water, alpha(new int[] {0x3DB8D8, 0x2A9CC8, 0x1F82B4, 0x16699E, 0x0F5286, 0x0A3A6B}[i], 235));
                    stroke(g, wave(CAPE_W, 5 + i * 2.1f, 0.5f, 5, i * 1.9f), 0.16f, 0xB0FFFFFF);
                }
                break;
            case "Sakura":
                stroke(g, curve(-0.5f, 3, 4, 2.5f, 6, 5, 10.5f, 4.2f), 0.5f, 0xFF6B3F45);
                stroke(g, curve(4.5f, 3.4f, 6, 2.6f, 7, 1.8f, 8.2f, 0.6f), 0.28f, 0xFF6B3F45);
                for (float[] p : new float[][] {{1.6f, 3.2f, 1.1f}, {4.1f, 2.6f, 1.25f}, {6.6f, 4.9f, 1.15f}, {8.4f, 1.5f, .95f}, {9, 5, .8f}}) blossom(g, p[0], p[1], p[2], 0xFFFFFFFF, 0xFFF06C97);
                for (int i = 0; i < 16; i++) petal(g, random.nextFloat() * CAPE_W, 6.5f + random.nextFloat() * 9, 0.35f + random.nextFloat() * 0.2f, random.nextFloat() * 6, 0xE0FFFFFF);
                break;
            case "Lava":
                for (int i = 0; i < 9; i++) {
                    Path2D crack = new Path2D.Float();
                    float x = random.nextFloat() * CAPE_W;
                    float y = random.nextFloat() * CAPE_H;
                    crack.moveTo(x, y);
                    for (int k = 0; k < 5; k++) crack.lineTo(x += random.nextFloat() * 4 - 2, y += random.nextFloat() * 2.4f - 0.4f);
                    stroke(g, crack, 0.95f, 0x50FF3B0A);
                    stroke(g, crack, 0.5f, 0xFFFF6A13);
                    stroke(g, crack, 0.18f, 0xFFFFE27A);
                }
                break;
            case "Frost":
                snowflake(g, 5, 6.5f, 3.4f);
                snowflake(g, 1.8f, 12.6f, 1.3f);
                snowflake(g, 8, 13, 1.6f);
                snowflake(g, 8.4f, 1.8f, 1);
                break;
            case "Circuit":
                for (int i = 0; i < 12; i++) {
                    float x = 0.8f + i % 6 * 1.7f;
                    float from = i < 6 ? 0 : CAPE_H;
                    float turn = i < 6 ? 2 + random.nextInt(5) : CAPE_H - 2 - random.nextInt(4);
                    float side = x + (random.nextBoolean() ? 0.85f : -0.85f);
                    float end = turn + (i < 6 ? 1.6f : -1.6f);
                    Path2D trace = new Path2D.Float();
                    trace.moveTo(x, from);
                    trace.lineTo(x, turn);
                    trace.lineTo(side, turn + (i < 6 ? 0.85f : -0.85f));
                    trace.lineTo(side, end);
                    stroke(g, trace, 0.2f, 0xFF25D8A0);
                    fill(g, circle(side, end, 0.34f), 0xFF8CFFDA);
                }
                fill(g, new Rectangle2D.Float(3, 6.6f, 4, 3), 0xFF0D4A3B);
                stroke(g, new Rectangle2D.Float(3, 6.6f, 4, 3), 0.18f, 0xFF8CFFDA);
                heartbeat(g, 3.5f, 8.1f, 3, 2, 0.22f);
                break;
            case "Checkers":
                for (int y = 0; y < 8; y++) for (int x = 0; x < 5; x++) if ((x + y) % 2 == 0) fill(g, new Rectangle2D.Float(x * 2, y * 2, 2, 2), 0xFFF1F1F5);
                break;
            case "Royal":
                stroke(g, new Rectangle2D.Float(0.6f, 0.6f, CAPE_W - 1.2f, CAPE_H - 1.2f), 0.4f, 0xFFE8B84A);
                Path2D crown = polygon(2.4f, 9.6f, 2, 5.6f, 3.7f, 7.4f, 5, 4.6f, 6.3f, 7.4f, 8, 5.6f, 7.6f, 9.6f);
                fill(g, crown, 0xFFF5CB5C);
                for (float[] p : new float[][] {{2, 5.4f}, {5, 4.4f}, {8, 5.4f}}) fill(g, circle(p[0], p[1], 0.42f), 0xFFFFE9A8);
                fill(g, new Rectangle2D.Float(2.4f, 10, 5.2f, 0.7f), 0xFFF5CB5C);
                fill(g, circle(5, 8.3f, 0.5f), 0xFFC0264E);
                break;
            case "Forest":
                for (int row = 0; row < 3; row++) {
                    int color = new int[] {0xFF5E9C70, 0xFF35704E, 0xFF14402B}[row];
                    float ground = 9 + row * 3.2f;
                    fill(g, new Rectangle2D.Float(0, ground, CAPE_W, CAPE_H), color);
                    for (int i = 0; i < 7; i++) {
                        float x = i * 1.7f + row * 0.6f - 0.4f;
                        float height = 2.4f + random.nextFloat() * 1.8f;
                        for (int k = 0; k < 3; k++) fill(g, polygon(x - 0.55f - k * 0.2f, ground - height * (0.62f - k * 0.31f), x, ground - height * (1 - k * 0.27f), x + 0.55f + k * 0.2f, ground - height * (0.62f - k * 0.31f)), color);
                    }
                }
                break;
            default:
                if (emblem) heartbeat(g, 1.5f, 7, 7, 5, 0.8f);
        }
    }

    private static void cloth(Graphics2D target, String design, int first, int second, float x, float y, float w, float h) {
        Graphics2D g = (Graphics2D) target.create();
        g.translate(x, y);
        g.clip(new Rectangle2D.Float(0, 0, w, h));
        Random random = new Random(design.hashCode());
        switch (design) {
            case "Classic Red": paisley(g, 0xFFB3202C, w, h); break;
            case "Classic Blue": paisley(g, 0xFF1F3F8F, w, h); break;
            case "Midnight":
                fill(g, new Rectangle2D.Float(0, 0, w, h), 0xFF14141C);
                stroke(g, new Line2D.Float(0, 0.3f, w, 0.3f), 0.18f, 0xFF8B5CFF);
                stroke(g, new Line2D.Float(0, h - 0.3f, w, h - 0.3f), 0.18f, 0xFF22D3EE);
                break;
            case "Dots":
                fill(g, new Rectangle2D.Float(0, 0, w, h), 0xFF2B2B38);
                for (int row = 0; row <= h; row++) for (float dx = row % 2 * 0.5f; dx <= w; dx++) fill(g, circle(dx, row + 0.5f, 0.24f), 0xFFF5F5F8);
                break;
            case "Stripes":
                fill(g, new Rectangle2D.Float(0, 0, w, h), 0xFFF2EEE6);
                for (float dx = -h; dx < w; dx += 2) fill(g, polygon(dx, h, dx + 1, h, dx + 1 + h, 0, dx + h, 0), 0xFF0F8F8C);
                break;
            case "Checkers":
                fill(g, new Rectangle2D.Float(0, 0, w, h), 0xFF17171E);
                for (int row = 0; row < h; row++) for (int dx = row % 2; dx < w; dx += 2) fill(g, new Rectangle2D.Float(dx, row, 1, 1), 0xFFF1F1F5);
                break;
            case "Flames":
                fill(g, new Rectangle2D.Float(0, 0, w, h), 0xFF17120F);
                for (int layer = 0; layer < 3; layer++) {
                    int color = new int[] {0xFFE03A12, 0xFFFF8A1E, 0xFFFFE066}[layer];
                    float height = h * (0.85f - layer * 0.25f);
                    for (float dx = 0; dx <= w; dx += 1) {
                        Path2D flame = new Path2D.Float();
                        float tip = h - height * ((int) dx % 2 == 0 ? 1 : 0.7f);
                        flame.moveTo(dx - 0.7f, h);
                        flame.quadTo(dx - 0.5f, h - height * 0.4f, dx + 0.15f, tip);
                        flame.quadTo(dx + 0.3f, h - height * 0.4f, dx + 0.7f, h);
                        fill(g, flame, color);
                    }
                }
                break;
            case "Stars":
                fill(g, new Rectangle2D.Float(0, 0, w, h), 0xFF23286B);
                for (int row = 0; row * 2 < h; row++) for (float dx = 1 + row % 2; dx < w; dx += 2) fill(g, star(dx, row * 2 + 1, 0.75f, 5, 0.42f), 0xFFFFE27A);
                break;
            case "Camo":
                fill(g, new Rectangle2D.Float(0, 0, w, h), 0xFF6B7A48);
                for (int i = 0; i < w * h / 2.5f; i++) {
                    int color = new int[] {0xFF3F4A2B, 0xFF8E8A5C, 0xFF2A2E20}[i % 3];
                    fill(g, new Ellipse2D.Float(random.nextFloat() * w - 1, random.nextFloat() * h - 0.5f, 1.2f + random.nextFloat() * 1.4f, 0.5f + random.nextFloat() * 0.6f), color);
                }
                break;
            case "Sakura":
                fill(g, new Rectangle2D.Float(0, 0, w, h), 0xFFF6B3C8);
                for (int row = 0; row * 2 < h; row++) for (float dx = 1 + row % 2 * 1.3f; dx < w; dx += 2.66f) blossom(g, dx, row * 2 + 1, 0.8f, 0xFFFFFFFF, 0xFFE0557F);
                break;
            case "Waves":
                fill(g, new Rectangle2D.Float(0, 0, w, h), 0xFF123A6B);
                for (float cy = h; cy > -1; cy -= 0.5f) {
                    float shift = Math.round((h - cy) * 2) % 2;
                    for (float dx = shift; dx <= w + 1; dx += 2) {
                        fill(g, circle(dx, cy + 0.5f, 1), 0xFF123A6B);
                        for (float r = 1; r > 0.2f; r -= 0.3f) stroke(g, circle(dx, cy + 0.5f, r), 0.12f, 0xFFE8F4FF);
                    }
                }
                break;
            default:
                g.setPaint(new GradientPaint(0, 0, new Color(first | 0xFF000000), 0, h, new Color(second | 0xFF000000)));
                g.fill(new Rectangle2D.Float(0, 0, w, h));
        }
        g.dispose();
    }

    private static void paisley(Graphics2D g, int color, float w, float h) {
        fill(g, new Rectangle2D.Float(0, 0, w, h), color);
        for (float edge : new float[] {0.22f, h - 0.22f}) for (float dx = 0.25f; dx < w; dx += 0.5f) fill(g, circle(dx, edge, 0.11f), 0xFFFFFFFF);
        for (float dx = 1; dx < w; dx += 2) {
            float cy = h / 2;
            Path2D drop = new Path2D.Float();
            float r = Math.min(0.55f, h / 4);
            drop.moveTo(dx - r, cy + r * 0.4f);
            drop.curveTo(dx - r, cy + r * 1.6f, dx + r, cy + r * 1.6f, dx + r, cy + r * 0.3f);
            drop.curveTo(dx + r, cy - r * 0.8f, dx + r * 0.2f, cy - r * 0.7f, dx + r * 0.5f, cy - r * 1.5f);
            drop.curveTo(dx - r * 0.4f, cy - r * 1.3f, dx - r, cy - r * 0.5f, dx - r, cy + r * 0.4f);
            stroke(g, drop, 0.14f, 0xFFFFFFFF);
            fill(g, circle(dx, cy + r * 0.45f, r * 0.32f), 0xFFFFFFFF);
            fill(g, circle(dx + 1, cy, 0.14f), 0xFFFFFFFF);
        }
    }

    private static int alpha(int rgb, int alpha) { return alpha << 24 | rgb & 0xFFFFFF; }

    private static void fill(Graphics2D g, Shape shape, int argb) {
        g.setColor(new Color(argb, true));
        g.fill(shape);
    }

    private static void stroke(Graphics2D g, Shape shape, float width, int argb) {
        g.setColor(new Color(argb, true));
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(shape);
    }

    private static void gradient(Graphics2D g, int[] colors, float x, float y, float w, float h, float end) {
        Color[] stops = new Color[colors.length];
        float[] places = new float[colors.length];
        for (int i = 0; i < stops.length; i++) {
            stops[i] = new Color(colors[i] | 0xFF000000);
            places[i] = i / (float) (stops.length - 1);
        }
        g.setPaint(new LinearGradientPaint(0, 0, 0, end, places, stops));
        g.fill(new Rectangle2D.Float(x, y, w, h));
    }

    private static Shape circle(float cx, float cy, float r) { return new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2); }

    private static Path2D polygon(float... points) {
        Path2D path = new Path2D.Float();
        path.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) path.lineTo(points[i], points[i + 1]);
        path.closePath();
        return path;
    }

    private static Path2D curve(float x, float y, float x1, float y1, float x2, float y2, float x3, float y3) {
        Path2D path = new Path2D.Float();
        path.moveTo(x, y);
        path.curveTo(x1, y1, x2, y2, x3, y3);
        return path;
    }

    private static Path2D wave(float w, float y, float height, float length, float shift) {
        Path2D path = new Path2D.Float();
        for (float x = 0; x <= w + 0.01f; x += 0.25f) {
            float wy = y + (float) Math.sin((x + shift) / length * Math.PI * 2) * height;
            if (x == 0) path.moveTo(x, wy);
            else path.lineTo(x, wy);
        }
        return path;
    }

    private static void hills(Graphics2D g, float y, float height, float length, float shift, int argb) {
        Path2D path = wave(CAPE_W, y, height, length, shift);
        path.lineTo(CAPE_W, CAPE_H);
        path.lineTo(0, CAPE_H);
        path.closePath();
        fill(g, path, argb);
    }

    private static Path2D star(float cx, float cy, float r, int points, float inner) {
        Path2D path = new Path2D.Float();
        for (int i = 0; i < points * 2; i++) {
            double angle = -Math.PI / 2 + Math.PI * i / points;
            double distance = i % 2 == 0 ? r : r * inner;
            if (i == 0) path.moveTo(cx + Math.cos(angle) * distance, cy + Math.sin(angle) * distance);
            else path.lineTo(cx + Math.cos(angle) * distance, cy + Math.sin(angle) * distance);
        }
        path.closePath();
        return path;
    }

    private static void stars(Graphics2D g, Random random, int count, float w, float h, float size) {
        for (int i = 0; i < count; i++) fill(g, circle(random.nextFloat() * w, random.nextFloat() * h, size * (0.4f + random.nextFloat() * 0.6f)), alpha(0xFFFFFF, 120 + random.nextInt(135)));
    }

    private static void petal(Graphics2D g, float x, float y, float r, float angle, int argb) {
        AffineTransform turn = AffineTransform.getRotateInstance(angle, x, y);
        fill(g, turn.createTransformedShape(new Ellipse2D.Float(x - r * 0.5f, y - r, r, r * 1.6f)), argb);
    }

    private static void blossom(Graphics2D g, float x, float y, float r, int petals, int heart) {
        for (int i = 0; i < 5; i++) {
            double angle = -Math.PI / 2 + Math.PI * 2 * i / 5;
            fill(g, circle(x + (float) Math.cos(angle) * r * 0.55f, y + (float) Math.sin(angle) * r * 0.55f, r * 0.42f), petals);
        }
        fill(g, circle(x, y, r * 0.28f), heart);
    }

    private static void snowflake(Graphics2D g, float cx, float cy, float r) {
        for (int i = 0; i < 6; i++) {
            AffineTransform turn = AffineTransform.getRotateInstance(Math.PI / 3 * i, cx, cy);
            Path2D arm = new Path2D.Float();
            arm.moveTo(cx, cy);
            arm.lineTo(cx, cy - r);
            for (float place : new float[] {0.5f, 0.75f}) {
                float branch = r * (1 - place) * 0.8f;
                arm.moveTo(cx - branch, cy - r * place - branch);
                arm.lineTo(cx, cy - r * place);
                arm.lineTo(cx + branch, cy - r * place - branch);
            }
            stroke(g, turn.createTransformedShape(arm), r * 0.09f, 0xFFFFFFFF);
        }
    }

    private static void heartbeat(Graphics2D g, float x, float cy, float w, float h, float thickness) {
        Path2D line = new Path2D.Float();
        for (float[] point : BEAT) {
            if (line.getCurrentPoint() == null) line.moveTo(x + point[0] * w, cy + point[1] * h);
            else line.lineTo(x + point[0] * w, cy + point[1] * h);
        }
        stroke(g, line, thickness, 0xFFFFFFFF);
    }
}

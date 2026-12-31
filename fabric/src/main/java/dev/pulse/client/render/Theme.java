package dev.pulse.client.render;

import java.awt.Color;
import java.util.function.IntSupplier;

/** The Pulse palette. Every screen and HUD element takes its colours from here. */
public final class Theme {
    public static final int PURPLE = 0xFF8B5CFF;
    public static final int CYAN = 0xFF22D3EE;
    public static final int BACKGROUND = 0xFF0B0B10;
    public static final int PANEL = 0xF2121219;
    public static final int SURFACE = 0xFF1A1A23;
    public static final int SURFACE_HOVER = 0xFF23232F;
    public static final int BORDER = 0x1FFFFFFF;
    public static final int TEXT = 0xFFF3F3F8;
    public static final int TEXT_MUTED = 0xFFA0A0B4;
    public static final int TEXT_FAINT = 0xFF6C6C80;
    public static final int DANGER = 0xFFFF5C7A;
    public static final int WARNING = 0xFFFFB547;
    public static final int SUCCESS = 0xFF3DDC97;
    public static final int HUD_BACKGROUND = 0x99101016;

    private Theme() { }

    private static IntSupplier first = () -> PURPLE;
    private static IntSupplier second = () -> CYAN;

    /** The player's accent colours. PURPLE and CYAN are the original ones and only used as defaults. */
    public static void accent(IntSupplier primary, IntSupplier secondary) {
        first = primary;
        second = secondary;
    }

    public static int primary() { return first.getAsInt() | 0xFF000000; }

    public static int secondary() { return second.getAsInt() | 0xFF000000; }

    /** A shade next to the original purple, moved to the same place beside the player's colour. */
    public static int primaryShade(int original) { return shade(original, PURPLE, primary()); }

    public static int secondaryShade(int original) { return shade(original, CYAN, secondary()); }

    /** Colour of a button's side; dark enough for its white label. */
    public static int button(int shade) {
        int color = shade;
        while (brightness(color) > 0.68) color = Colors.mix(color, 0xFF000000, 0.08);
        return color;
    }

    /** Defaults in an original colour follow the accent and keep their opacity. */
    public static int accented(int argb) {
        int rgb = argb & 0xFFFFFF;
        if (rgb == (PURPLE & 0xFFFFFF)) return Colors.withAlpha(primary(), argb >>> 24);
        return rgb == (CYAN & 0xFFFFFF) ? Colors.withAlpha(secondary(), argb >>> 24) : argb;
    }

    private static int shade(int original, int from, int to) {
        if (from == to) return original;
        float[] a = hsb(original);
        float[] b = hsb(from);
        float[] c = hsb(to);
        int rgb = Color.HSBtoRGB(c[0] + a[0] - b[0], Math.min(1, c[1] * a[1] / b[1]), Math.min(1, c[2] * a[2] / b[2]));
        return original & 0xFF000000 | rgb & 0xFFFFFF;
    }

    private static float[] hsb(int argb) { return Color.RGBtoHSB(argb >> 16 & 255, argb >> 8 & 255, argb & 255, null); }

    private static double brightness(int argb) { return (0.299 * (argb >> 16 & 255) + 0.587 * (argb >> 8 & 255) + 0.114 * (argb & 255)) / 255; }
}

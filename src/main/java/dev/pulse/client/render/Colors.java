package dev.pulse.client.render;

/** ARGB helpers. */
public final class Colors {
    private Colors() { }

    public static int alpha(int argb, double factor) {
        int a = (int) Math.round((argb >>> 24) * Math.max(0, Math.min(1, factor)));
        return a << 24 | argb & 0xFFFFFF;
    }

    public static int withAlpha(int argb, int alpha) { return alpha << 24 | argb & 0xFFFFFF; }

    public static int mix(int a, int b, double t) {
        t = Math.max(0, Math.min(1, t));
        int result = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int from = a >>> shift & 255;
            int to = b >>> shift & 255;
            result |= (int) Math.round(from + (to - from) * t) << shift;
        }
        return result;
    }
}

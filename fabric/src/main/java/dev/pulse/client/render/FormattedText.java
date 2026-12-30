package dev.pulse.client.render;

/** Draws text containing Minecraft's section-sign codes in the Pulse typeface. */
public final class FormattedText {
    private static final String CODES = "0123456789abcdef";
    private static final int[] PALETTE = {0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
            0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};

    private FormattedText() { }

    public static float draw(String text, float x, float y, float size, int argb) { return run(text, x, y, size, argb, true); }

    public static float width(String text, float size) { return run(text, 0, 0, size, 0, false); }

    private static float run(String text, float x, float y, float size, int base, boolean draw) {
        float start = x;
        int color = base;
        PulseFont font = Fonts.MEDIUM;
        int from = 0;
        for (int i = 0; i <= text.length(); i++) {
            boolean code = i + 1 < text.length() && text.charAt(i) == '\u00a7';
            if (i < text.length() && !code) continue;
            if (i > from) {
                String part = text.substring(from, i);
                x += draw ? font.draw(part, x, y, size, color) : font.width(part, size);
            }
            if (!code) break;
            char format = Character.toLowerCase(text.charAt(i + 1));
            if (format == '#' && i + 8 <= text.length()) {
                color = base & 0xFF000000 | Integer.parseInt(text.substring(i + 2, i + 8), 16);
                font = Fonts.MEDIUM;
                i += 7;
                from = i + 1;
                continue;
            }
            int index = CODES.indexOf(format);
            if (index >= 0) {
                color = base & 0xFF000000 | PALETTE[index];
                font = Fonts.MEDIUM;
            } else if (format == 'l') {
                font = Fonts.BOLD;
            } else if (format == 'r') {
                color = base;
                font = Fonts.MEDIUM;
            }
            i++;
            from = i + 1;
        }
        return x - start;
    }
}

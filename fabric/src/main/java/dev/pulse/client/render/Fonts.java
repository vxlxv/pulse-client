package dev.pulse.client.render;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** The client's typefaces. First use must be on the render thread. */
public final class Fonts {
    public static final PulseFont REGULAR = new PulseFont("Inter-Regular.ttf");
    public static final PulseFont MEDIUM = new PulseFont("Inter-Medium.ttf");
    public static final PulseFont BOLD = new PulseFont("Inter-SemiBold.ttf");
    private static final PulseFont ICONS = new PulseFont("lucide.ttf");
    private static final Map<String, String> CODEPOINTS = loadCodepoints();

    private Fonts() { }

    /** Draws a Lucide icon (https://lucide.dev names, e.g. "music") in a size x size box. */
    public static void icon(String name, float x, float y, float size, int argb) {
        String glyph = CODEPOINTS.get(name);
        if (glyph == null) glyph = CODEPOINTS.get("circle-help");
        if (glyph != null) ICONS.draw(glyph, x, y, size, argb);
    }

    public static boolean hasIcon(String name) { return CODEPOINTS.containsKey(name); }

    private static Map<String, String> loadCodepoints() {
        Map<String, String> result = new HashMap<>();
        try (InputStream in = Fonts.class.getResourceAsStream("/assets/pulse/fonts/lucide.json")) {
            JsonObject json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
                result.put(entry.getKey(), new String(Character.toChars(entry.getValue().getAsInt())));
            }
        } catch (Exception e) {
            org.apache.logging.log4j.LogManager.getLogger("Pulse/Render").error("Could not load icon table", e);
        }
        return result;
    }
}

package dev.pulse.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.pulse.client.render.Theme;

import java.util.Locale;

/** ARGB colour, stored as "#AARRGGBB". */
public final class ColorSetting extends Setting<Integer> {
    public ColorSetting(String id, String name, String description, int defaultArgb) {
        super(id, name, description, defaultArgb);
    }

    /** The colour to draw with. As long as the player has not changed it, a default in a Pulse colour follows the accent. */
    public int argb() { return get().equals(defaultValue()) ? Theme.accented(get()) : get(); }

    public static String format(int argb) { return String.format(Locale.ROOT, "#%08X", argb); }

    /** Accepts #RRGGBB (opaque) and #AARRGGBB, with or without the hash. */
    public static int parse(String text) {
        String hex = text.trim().startsWith("#") ? text.trim().substring(1) : text.trim();
        if (!hex.matches("[0-9a-fA-F]{6}|[0-9a-fA-F]{8}")) throw new IllegalArgumentException("bad colour: " + text);
        long parsed = Long.parseLong(hex, 16);
        return (int) (hex.length() == 6 ? parsed | 0xFF000000L : parsed);
    }

    @Override public JsonElement toJson() { return new JsonPrimitive(format(get())); }
    @Override public void fromJson(JsonElement json) { set(parse(json.getAsString())); }
}

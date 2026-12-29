package dev.pulse.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** An LWJGL key code, or a mouse button encoded like vanilla does (button - 100). 0 means unbound. */
public final class KeySetting extends Setting<Integer> {
    public static final int NONE = 0;

    public KeySetting(String id, String name, String description, int defaultKey) {
        super(id, name, description, defaultKey);
    }

    public int key() { return get(); }
    public boolean isBound() { return get() != NONE; }
    public void unbind() { set(NONE); }

    @Override protected Integer sanitize(Integer candidate) {
        return candidate != null && candidate >= -100 && candidate < 256 ? candidate : null;
    }

    @Override public JsonElement toJson() { return new JsonPrimitive(get()); }
    @Override public void fromJson(JsonElement json) { set(json.getAsInt()); }
}

package dev.pulse.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String id, String name, String description, boolean defaultValue) {
        super(id, name, description, defaultValue);
    }

    public boolean on() { return get(); }
    public void toggle() { set(!get()); }

    @Override public JsonElement toJson() { return new JsonPrimitive(get()); }

    @Override public void fromJson(JsonElement json) {
        if (!json.getAsJsonPrimitive().isBoolean()) throw new IllegalArgumentException("not a boolean");
        set(json.getAsBoolean());
    }
}

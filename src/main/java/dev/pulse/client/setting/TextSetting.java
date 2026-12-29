package dev.pulse.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class TextSetting extends Setting<String> {
    private final int maxLength;

    public TextSetting(String id, String name, String description, String defaultValue, int maxLength) {
        super(id, name, description, defaultValue);
        this.maxLength = maxLength;
    }

    public int maxLength() { return maxLength; }

    @Override protected String sanitize(String candidate) {
        if (candidate == null) return null;
        return candidate.length() > maxLength ? candidate.substring(0, maxLength) : candidate;
    }

    @Override public JsonElement toJson() { return new JsonPrimitive(get()); }
    @Override public void fromJson(JsonElement json) { set(json.getAsString()); }
}

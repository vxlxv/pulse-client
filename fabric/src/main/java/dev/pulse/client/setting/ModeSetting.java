package dev.pulse.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** A dropdown: one of a fixed list of options. The first option is the default. */
public final class ModeSetting extends Setting<String> {
    private final List<String> options;

    public ModeSetting(String id, String name, String description, String... options) {
        super(id, name, description, options[0]);
        this.options = Collections.unmodifiableList(Arrays.asList(options));
    }

    public List<String> options() { return options; }
    public boolean is(String option) { return get().equals(option); }
    public void cycle() { set(options.get((options.indexOf(get()) + 1) % options.size())); }

    @Override protected String sanitize(String candidate) { return options.contains(candidate) ? candidate : null; }
    @Override public JsonElement toJson() { return new JsonPrimitive(get()); }
    @Override public void fromJson(JsonElement json) { set(json.getAsString()); }
}

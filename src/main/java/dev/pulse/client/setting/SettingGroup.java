package dev.pulse.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;

/** A named, persisted collection of settings. Modules and client-wide option pages are both groups. */
public class SettingGroup {
    private final String id;
    private final String name;
    private final String description;
    private final List<Setting<?>> settings = new ArrayList<>();
    private Runnable changeListener = () -> { };

    public SettingGroup(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public final String id() { return id; }
    public final String name() { return name; }
    public final String description() { return description; }
    public final List<Setting<?>> settings() { return Collections.unmodifiableList(settings); }

    public final <S extends Setting<?>> S add(S setting) {
        for (Setting<?> existing : settings) {
            if (existing.id().equals(setting.id())) throw new IllegalStateException("Duplicate setting " + id + "." + setting.id());
        }
        settings.add(setting);
        setting.bindListener(() -> {
            onSettingChanged(setting);
            changed();
        });
        return setting;
    }

    /** Adds a setting that the UI only shows while the condition holds. */
    public final <S extends Setting<?>> S add(S setting, BooleanSupplier visibleWhen) {
        add(setting).setVisibility(visibleWhen);
        return setting;
    }

    protected void onSettingChanged(Setting<?> setting) { }

    protected final void changed() { changeListener.run(); }

    public final void setChangeListener(Runnable listener) { this.changeListener = listener; }

    public void resetToDefaults() {
        for (Setting<?> setting : settings) setting.reset();
    }

    public JsonObject toJson() {
        JsonObject values = new JsonObject();
        for (Setting<?> setting : settings) values.add(setting.id(), setting.toJson());
        JsonObject json = new JsonObject();
        json.add("settings", values);
        return json;
    }

    /** Applies stored values. Missing or malformed entries fall back to defaults; problems are appended to warnings. */
    public void fromJson(JsonObject json, List<String> warnings) {
        JsonElement stored = json.get("settings");
        JsonObject values = stored != null && stored.isJsonObject() ? stored.getAsJsonObject() : new JsonObject();
        for (Setting<?> setting : settings) {
            JsonElement value = values.get(setting.id());
            if (value == null) {
                setting.reset();
                continue;
            }
            try {
                setting.fromJson(value);
            } catch (RuntimeException e) {
                setting.reset();
                warnings.add(id + "." + setting.id() + ": " + e.getMessage());
            }
        }
    }
}

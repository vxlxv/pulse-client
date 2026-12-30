package dev.pulse.client.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.pulse.client.setting.KeySetting;
import dev.pulse.client.setting.SettingGroup;

import java.util.List;

/**
 * A feature the user can switch on and off.
 *
 * <p>While enabled, the module instance is registered on the Forge event bus, so {@code @SubscribeEvent} methods
 * run only when they are needed. Release anything acquired in {@link #onEnable()} in {@link #onDisable()}.
 */
public abstract class Module extends SettingGroup {
    private final Category category;
    private final String icon;
    private final KeySetting bind;
    private boolean enabled;
    private ModuleManager manager;

    /** @param icon Lucide icon name, e.g. "crosshair" */
    protected Module(String id, String name, String description, Category category, String icon) {
        this(id, name, description, category, icon, KeySetting.NONE);
    }

    /** @param defaultKey LWJGL key code this module is bound to out of the box */
    protected Module(String id, String name, String description, Category category, String icon, int defaultKey) {
        super(id, name, description);
        this.category = category;
        this.icon = icon;
        this.bind = add(new KeySetting("bind", "Keybind", "Key that triggers this module", defaultKey));
    }

    public final Category category() { return category; }
    public final String icon() { return icon; }
    public final KeySetting bind() { return bind; }
    public final boolean isEnabled() { return enabled; }

    public boolean enabledByDefault() { return false; }

    /** Ids of modules that must be enabled for this one to work; they are enabled along with it. */
    public String[] dependencies() { return new String[0]; }

    /** Extra search terms for the mod menu. */
    public String[] keywords() { return new String[0]; }

    /** For base classes; modules override {@link #onEnable()}. */
    protected void beforeEnable() { }

    protected void onEnable() { }

    protected void onDisable() { }

    /** Called when the bound key goes down while no screen is open. Toggles the module unless overridden. */
    public void onBindPressed() { toggle(); }

    /** Called when the bound key goes up again. */
    public void onBindReleased() { }

    public final void toggle() { setEnabled(!enabled); }

    public final void setEnabled(boolean enable) {
        if (enable == enabled) return;
        if (manager == null) throw new IllegalStateException(id() + " is not registered");
        manager.changeState(this, enable);
    }

    final void attach(ModuleManager owner) { this.manager = owner; }

    final void applyState(boolean enable) {
        enabled = enable;
        if (enable) beforeEnable();
        if (enable) onEnable();
        else onDisable();
    }

    final void forceDisabled() { enabled = false; }

    @Override public void resetToDefaults() {
        super.resetToDefaults();
        setEnabled(enabledByDefault());
    }

    @Override public JsonObject toJson() {
        JsonObject json = super.toJson();
        json.addProperty("enabled", enabled);
        return json;
    }

    @Override public void fromJson(JsonObject json, List<String> warnings) {
        super.fromJson(json, warnings);
        boolean enable = enabledByDefault();
        JsonElement stored = json.get("enabled");
        if (stored != null) {
            if (stored.isJsonPrimitive() && stored.getAsJsonPrimitive().isBoolean()) enable = stored.getAsBoolean();
            else warnings.add(id() + ".enabled: not a boolean");
        }
        setEnabled(enable);
    }
}

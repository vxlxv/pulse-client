package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;

public final class DamageTilt extends Module {
    private static DamageTilt instance;

    private final NumberSetting strength = add(new NumberSetting("strength", "Strength", "100% is vanilla", 30, 0, 100, 5, "%"));

    public DamageTilt() {
        super("damage_tilt", "Damage Tilt", "Changes how far the camera tilts when you are hurt", Category.VISUAL, "move-3d");
        instance = this;
    }

    public static float strength() { return instance == null || !instance.isEnabled() ? 1 : instance.strength.asFloat() / 100; }
}

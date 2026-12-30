package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;

public final class ReducedNausea extends Module {
    private static ReducedNausea instance;

    private final NumberSetting strength = add(new NumberSetting("strength", "Strength", "How much of the distortion remains", 30, 0, 100, 5, "%"));

    public ReducedNausea() {
        super("reduced_nausea", "Reduced Nausea", "Weakens the wobbling view of nausea and portals", Category.VISUAL, "waves");
        instance = this;
    }

    public static float strength() { return instance == null || !instance.isEnabled() ? 1 : instance.strength.asFloat() / 100; }
}

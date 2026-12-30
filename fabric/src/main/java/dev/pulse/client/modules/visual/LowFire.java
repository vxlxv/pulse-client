package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;

public final class LowFire extends Module {
    private static LowFire instance;

    private final NumberSetting height = add(new NumberSetting("height", "Height", "", 50, 0, 100, 5, "%"));
    private final NumberSetting opacity = add(new NumberSetting("opacity", "Opacity", "", 80, 0, 100, 5, "%"));

    public LowFire() {
        super("low_fire", "Low Fire", "Lowers the flames that cover your view while burning", Category.VISUAL, "flame");
        instance = this;
    }

    /** How far down to move the overlay, whose flames are one unit tall and about half visible. */
    public static float drop() { return instance == null || !instance.isEnabled() ? 0 : (1 - instance.height.asFloat() / 100) * 0.5f; }

    public static float opacity() { return instance == null || !instance.isEnabled() ? 1 : instance.opacity.asFloat() / 100; }
}

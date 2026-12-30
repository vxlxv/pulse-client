package dev.pulse.client.modules.combat;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.ColorSetting;

public final class HitColor extends Module {
    private static HitColor instance;

    private final ColorSetting color = add(new ColorSetting("color", "Colour", "Opacity sets the strength", 0x808B5CFF));

    public HitColor() {
        super("hit_color", "Hit Color", "Changes the red colour of entities that were just hurt", Category.COMBAT, "palette");
        instance = this;
    }

    /** @param channel 0 red, 1 green, 2 blue, 3 strength */
    public static float channel(int channel, float vanilla) {
        if (instance == null || !instance.isEnabled()) return vanilla;
        int shift = channel == 3 ? 24 : 16 - channel * 8;
        return (instance.color.argb() >>> shift & 255) / 255f;
    }
}

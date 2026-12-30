package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;

import java.awt.Color;

public final class EnchantmentGlint extends Module {
    private static final float ARMOR_BRIGHTNESS = 0.6f;
    private static EnchantmentGlint instance;

    private final BooleanSetting hide = add(new BooleanSetting("hide", "Hide the glint", "", false));
    private final BooleanSetting rainbow = add(new BooleanSetting("rainbow", "Rainbow", "", false), () -> !hide.on());
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "Opacity sets the brightness", 0xFF22D3EE), () -> !hide.on() && !rainbow.on());

    public EnchantmentGlint() {
        super("enchantment_glint", "Custom Enchantment Glint", "Changes the colour of the shimmer on enchanted items and armour", Category.VISUAL, "sparkles");
        instance = this;
    }

    private int rgb() {
        if (hide.on()) return 0;
        if (rainbow.on()) return Color.HSBtoRGB(System.currentTimeMillis() % 4000 / 4000f, 0.7f, 0.8f) & 0xFFFFFF;
        // The glint is added to the picture, so darker means weaker.
        return Colors.mix(0, color.argb() & 0xFFFFFF, (color.argb() >>> 24) / 255.0) & 0xFFFFFF;
    }

    public static int item(int vanilla) { return instance == null || !instance.isEnabled() ? vanilla : 0xFF000000 | instance.rgb(); }

    /** @param channel 0 red, 1 green, 2 blue */
    public static float armor(int channel, float vanilla) {
        return instance == null || !instance.isEnabled() ? vanilla : (instance.rgb() >> 16 - channel * 8 & 255) / 255f * ARMOR_BRIGHTNESS;
    }
}

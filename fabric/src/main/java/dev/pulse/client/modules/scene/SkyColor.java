package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;

/** Tints the sky. Night, rain and caves stay as dark as they are. */
public final class SkyColor extends Module {
    private static SkyColor instance;

    private final ColorSetting color = add(new ColorSetting("color", "Colour", "Opacity sets the strength", 0xC08B5CFF));
    private final BooleanSetting horizon = add(new BooleanSetting("horizon", "Horizon", "Also tint the haze in the distance", true));

    public SkyColor() {
        super("sky_color", "Sky Color", "Gives the sky a colour of your choice", Category.VISUAL, "palette");
        instance = this;
    }

    /** One channel of the tinted colour, as bright as the original. */
    static double tint(double original, double brightness, int channel, double strength) {
        return original + (brightness * channel / 255 - original) * strength;
    }

    public static int sky(int original) { return instance == null || !instance.isEnabled() ? original : instance.apply(original); }

    public static int fog(int original) { return instance == null || !instance.horizon.on() ? original : sky(original); }

    private int apply(int original) {
        int argb = color.argb();
        double strength = (argb >>> 24) / 255.0;
        double brightness = Math.max(original >> 16 & 255, Math.max(original >> 8 & 255, original & 255));
        int result = original & 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            long tinted = Math.round(tint(original >> shift & 255, brightness, argb >> shift & 255, strength));
            result |= (int) Math.max(0, Math.min(255, tinted)) << shift;
        }
        return result;
    }
}

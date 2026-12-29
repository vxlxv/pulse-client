package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;

/** Brightens the lightmap texture, so the brightness in the video settings stays as it is. */
public final class Fullbright extends Module {
    private static final float FADE_PER_TICK = 0.2f;
    private static Fullbright instance;

    private final NumberSetting strength = add(new NumberSetting("strength", "Strength", "", 100, 5, 100, 5, "%"));
    private float amount;

    public Fullbright() {
        super("fullbright", "Fullbright", "Makes dark places bright", Category.VISUAL, "sun");
        instance = this;
    }

    @Override public String[] keywords() { return new String[] {"gamma", "night vision", "brightness"}; }

    /** Called whenever vanilla has recalculated the lightmap, once per tick. Fades in and out. */
    public static void apply(int[] lightmap) {
        if (instance == null) return;
        float target = instance.isEnabled() ? instance.strength.asFloat() / 100 : 0;
        if (target == 0 && instance.amount == 0) return;
        instance.amount += (target - instance.amount) * FADE_PER_TICK;
        if (Math.abs(target - instance.amount) < 0.01f) instance.amount = target;
        for (int i = 0; i < lightmap.length; i++) lightmap[i] = brighten(lightmap[i], instance.amount);
    }

    static int brighten(int argb, float amount) {
        int red = argb >> 16 & 255;
        int green = argb >> 8 & 255;
        int blue = argb & 255;
        red += (int) ((255 - red) * amount);
        green += (int) ((255 - green) * amount);
        blue += (int) ((255 - blue) * amount);
        return argb & 0xFF000000 | red << 16 | green << 8 | blue;
    }
}

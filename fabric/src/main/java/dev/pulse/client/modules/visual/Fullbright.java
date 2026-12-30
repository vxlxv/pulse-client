package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;

/** Raises the light every place has by itself, so the brightness in the video settings stays as it is. */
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

    /** Called whenever the game recalculates the lightmap, once per tick. Fades in and out. */
    public static float ambient(float vanilla) {
        if (instance == null) return vanilla;
        float target = instance.isEnabled() ? instance.strength.asFloat() / 100 : 0;
        instance.amount += (target - instance.amount) * FADE_PER_TICK;
        if (Math.abs(target - instance.amount) < 0.01f) instance.amount = target;
        return vanilla + (1 - vanilla) * instance.amount;
    }
}

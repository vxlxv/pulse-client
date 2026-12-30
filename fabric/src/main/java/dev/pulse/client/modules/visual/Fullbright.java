package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;

/** Raises the light every place has by itself, so the brightness in the video settings stays as it is. */
public final class Fullbright extends Module {
    private static final float FADE_SECONDS = 0.2f;
    private static Fullbright instance;

    private final NumberSetting strength = add(new NumberSetting("strength", "Strength", "", 100, 5, 100, 5, "%"));
    private float amount;
    private long lastTime;

    public Fullbright() {
        super("fullbright", "Fullbright", "Makes dark places bright", Category.VISUAL, "sun");
        instance = this;
    }

    @Override public String[] keywords() { return new String[] {"gamma", "night vision", "brightness"}; }

    /** Called whenever the game recalculates the lightmap, at most once per tick. Fades in and out. */
    public static float ambient(float vanilla) {
        if (instance == null) return vanilla;
        float target = instance.isEnabled() ? instance.strength.asFloat() / 100 : 0;
        long now = System.nanoTime();
        // By time and not by call, so the fade takes no longer when the game runs slowly.
        instance.amount = fade(instance.amount, target, (now - instance.lastTime) / 1.0e9);
        instance.lastTime = now;
        return vanilla + (1 - vanilla) * instance.amount;
    }

    static float fade(float amount, float target, double seconds) {
        float result = target + (amount - target) * (float) Math.exp(-seconds / FADE_SECONDS);
        return Math.abs(target - result) < 0.01f ? target : result;
    }
}

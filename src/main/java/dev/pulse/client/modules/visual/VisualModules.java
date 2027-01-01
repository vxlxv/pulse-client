package dev.pulse.client.modules.visual;

import dev.pulse.client.module.ModuleManager;

public final class VisualModules {
    private VisualModules() { }

    public static void register(ModuleManager modules) {
        modules.register(new Hitboxes());
        modules.register(new Crosshair());
        modules.register(new Zoom());
        modules.register(new DynamicLights());
        modules.register(new Fullbright());
        modules.register(new ParticleControl());
        modules.register(new WeatherVisuals());
        modules.register(new LowFire());
        modules.register(new PumpkinOverlay());
        modules.register(new ReducedNausea());
        modules.register(new DamageTilt());
        modules.register(new DamageTint());
        modules.register(new Freelook());
        modules.register(new Snaplook());
        modules.register(new OldAnimations());
        modules.register(new ItemPhysics());
        modules.register(new FlatItems());
        modules.register(new PotionHighlight());
        modules.register(new MotionBlur());
        modules.register(new EnchantmentGlint());
        modules.register(new RarityColors());
        modules.register(new Vignette());
        modules.register(new NightLight());
        modules.register(new CinemaBars());
        modules.register(new PhotoGrid());
        modules.register(new SpeedLines());
        modules.register(new ColorFilter());
        modules.register(new HotbarStyle());
        modules.register(new Watermark());
    }
}

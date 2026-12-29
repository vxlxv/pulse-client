package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.biome.BiomeGenBase;

/** Only drawing is affected. The game still knows that it rains, so mechanics and sounds stay the same. */
public final class WeatherVisuals extends Module {
    private static final float SNOW_BELOW = 0.15f;
    private static WeatherVisuals instance;

    private final BooleanSetting hideRain = add(new BooleanSetting("hideRain", "Hide rain", "", true));
    private final BooleanSetting hideSnow = add(new BooleanSetting("hideSnow", "Hide snowfall", "", true));
    private final BooleanSetting hideDarkness = add(new BooleanSetting("hideDarkness", "Hide sky darkening", "Keep a clear sky in rain and thunderstorms", true));
    private final BooleanSetting hideFlash = add(new BooleanSetting("hideFlash", "Hide lightning flash", "The sky no longer lights up when lightning strikes", true));

    public WeatherVisuals() {
        super("weather_visuals", "Weather Visuals", "Hides rain, snow, dark skies or lightning flashes", Category.VISUAL, "cloud-off");
        instance = this;
    }

    private static boolean active() { return instance != null && instance.isEnabled(); }

    public static boolean hidesRain() { return active() && instance.hideRain.on(); }
    public static boolean hidesFlash() { return active() && instance.hideFlash.on(); }

    /** Rain or thunder strength to use for colours. */
    public static float skyStrength(float strength) { return active() && instance.hideDarkness.on() ? 0 : strength; }

    /** Mountain tops get snow in rainy biomes, so the temperature at the viewer's height decides. */
    public static boolean hidesFallingIn(BiomeGenBase biome) {
        if (!active()) return false;
        Entity viewer = Minecraft.getMinecraft().getRenderViewEntity();
        boolean snow = biome.getFloatTemperature(new BlockPos(viewer)) < SNOW_BELOW;
        return snow ? instance.hideSnow.on() : instance.hideRain.on();
    }
}

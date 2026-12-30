package dev.pulse.client.modules.visual;

import net.minecraft.world.attribute.WeatherAttributes;

/** The weather as far as it should darken the sky. */
public record SeenWeather(WeatherAttributes.WeatherAccess real) implements WeatherAttributes.WeatherAccess {
    @Override public float rainLevel() { return WeatherVisuals.skyStrength(real.rainLevel()); }

    @Override public float thunderLevel() { return WeatherVisuals.skyStrength(real.thunderLevel()); }
}

package dev.pulse.client.modules.info;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Theme;
import net.minecraft.world.attribute.EnvironmentAttributes;

public final class WeatherInfo extends HudModule {
    private static final String[] MOONS = {"Full moon", "Waning gibbous", "Last quarter", "Waning crescent",
            "New moon", "Waxing crescent", "First quarter", "Waxing gibbous"};

    public WeatherInfo() {
        super("weather_info", "Weather and Moon", "Current weather and moon phase", Category.HUD, "moon");
    }

    @Override public float width(boolean preview) { return 122; }
    @Override public float height(boolean preview) { return 38; }

    @Override protected void draw(float partialTicks, boolean preview) {
        String weather = "Clear";
        int weatherIcon = 1;
        int moon = 0;
        if (!preview && mc.level != null && mc.player != null) {
            weather = mc.level.isThundering() ? "Thunder" : mc.level.isRaining() ? "Rain" : "Clear";
            weatherIcon = mc.level.isThundering() || mc.level.isRaining() ? 2 : 1;
            moon = mc.level.environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, mc.player.position()).index();
        }
        String icon = weatherIcon == 1 ? "sun" : "cloud-rain";
        Fonts.icon(icon, 6, 6, 12, weatherIcon == 1 ? Theme.WARNING : Theme.secondary());
        text(weather, 24, 5, textColor.argb());
        Fonts.icon("moon", 6, 21, 12, Theme.primary());
        String moonText = MOONS[Math.floorMod(moon, MOONS.length)];
        text(moonText, 24, 20, textColor.argb());
    }
}

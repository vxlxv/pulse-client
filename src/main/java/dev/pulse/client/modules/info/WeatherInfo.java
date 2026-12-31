package dev.pulse.client.modules.info;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Theme;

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
        if (!preview && mc.theWorld != null) {
            weather = mc.theWorld.isThundering() ? "Thunder" : mc.theWorld.isRaining() ? "Rain" : "Clear";
            weatherIcon = mc.theWorld.isThundering() || mc.theWorld.isRaining() ? 2 : 1;
            moon = mc.theWorld.getMoonPhase();
        }
        String icon = weatherIcon == 1 ? "sun" : "cloud-rain";
        Fonts.icon(icon, 6, 6, 12, weatherIcon == 1 ? Theme.WARNING : Theme.secondary());
        text(weather, 24, 5, textColor.argb());
        Fonts.icon("moon", 6, 21, 12, Theme.primary());
        String moonText = MOONS[Math.floorMod(moon, MOONS.length)];
        text(moonText, 24, 20, textColor.argb());
    }
}

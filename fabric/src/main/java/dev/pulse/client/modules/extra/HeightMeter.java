package dev.pulse.client.modules.extra;

import java.util.Locale;
import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Privacy;

public final class HeightMeter extends HudModule {
    public HeightMeter() {
        super("height_meter", "Height Meter", "Your height between the lowest and highest place you can build, with the sea level", Category.HUD, "mountain");
    }

    @Override public boolean hasContent() {
        return mc.level != null && mc.player != null && !Privacy.get().hideCoordinates();
    }
    @Override public float width(boolean preview) { return 54; }
    @Override public float height(boolean preview) { return 90; }

    @Override protected void draw(float partialTicks, boolean preview) {
        int lowest = preview ? -64 : mc.level.dimensionType().minY();
        int highest = preview ? 320 : mc.level.dimensionType().minY() + mc.level.dimensionType().height();
        double height = preview ? 64 : mc.player.getY();
        double fraction = HeightScaleLogic.fraction(height, lowest, highest);
        Render2D.rounded(6, 6, 4, 78, 2, 0x80000000);
        Render2D.rounded(6, 84 - (float) (78 * fraction), 4, (float) (78 * fraction), 2, Theme.primary());
        float seaY = 84 - (float) (78 * HeightScaleLogic.fraction(preview ? 63 : mc.level.getSeaLevel(), lowest, highest));
        Render2D.line(6, seaY, 13, seaY, 1, Colors.alpha(Theme.secondary(), 0.9));
        float y = 84 - (float) (78 * fraction);
        Render2D.circle(8, y, 3, Theme.secondary());
        text(String.format(Locale.ROOT, "%.0f", Math.floor(height)), 14, y - 5, textColor.argb());
        // Near a limit the own height takes its place.
        if (y > 16) text(String.valueOf(highest), 14, 2, Theme.TEXT_MUTED);
        if (y < 72) text(String.valueOf(lowest), 14, 78, Theme.TEXT_MUTED);
    }
}

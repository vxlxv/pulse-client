package dev.pulse.client.modules.extra;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import net.minecraft.world.level.Level;

public final class DaylightBar extends HudModule {
    private static final float WIDTH = 120;
    private static final float HEIGHT = 18;

    public DaylightBar() {
        super("daylight_bar", "Daylight Bar", "The whole Minecraft day as a bar, with the sun or moon where it is now", Category.HUD, "sun");
    }

    @Override public boolean hasContent() { return mc.level != null && mc.player != null && mc.level.dimension() == Level.OVERWORLD; }
    @Override public float width(boolean preview) { return WIDTH; }
    @Override public float height(boolean preview) { return HEIGHT; }

    @Override protected void draw(float partialTicks, boolean preview) {
        long time = preview ? 6000 : mc.level.getDayTime();
        long day = SleepTimerLogic.normalize(time);
        Render2D.rounded(6, 8, 108, 4, 2, Theme.secondary());
        Render2D.rect(6 + 108 * 12542f / 24000f, 8, 108 * (23459f - 12542f) / 24000f, 4, 0xFF4A4A66);
        float marker = 6 + 108 * day / 24000f;
        boolean night = day >= 12542 && day <= 23459;
        Fonts.icon(night ? "moon" : "sun", marker - 5, 1, 10, night ? Theme.primary() : Theme.WARNING);
        Render2D.line(marker, 10, marker, 15, 1, Colors.alpha(Theme.TEXT, 0.8));
    }
}

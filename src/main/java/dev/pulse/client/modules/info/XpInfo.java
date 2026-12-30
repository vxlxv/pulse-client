package dev.pulse.client.modules.info;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;

public final class XpInfo extends HudModule {
    public XpInfo() {
        super("xp_info", "Experience Information", "Level, points to next level and experience bar", Category.HUD, "sparkles");
    }

    @Override public boolean hasContent() { return mc.thePlayer != null || previewContent(); }
    private boolean previewContent() { return false; }
    @Override public float width(boolean preview) { return 88; }
    @Override public float height(boolean preview) { return 23; }

    @Override protected void draw(float partialTicks, boolean preview) {
        int level = preview ? 31 : mc.thePlayer.experienceLevel;
        float experience = preview ? 0.5f : mc.thePlayer.experience;
        int cap = InfoFormat.xpBarCap(level);
        int points = InfoFormat.xpPointsToNext(level, experience, cap);
        text("Lv " + level + "  " + points + " xp", 6, 4, textColor.argb());
        Render2D.rounded(6, 16, 76, 3, 1.5f, 0x80000000);
        Render2D.rounded(6, 16, 76 * experience, 3, 1.5f, Theme.SUCCESS);
    }
}

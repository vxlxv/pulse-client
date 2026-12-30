package dev.pulse.client.modules.info;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.ModeSetting;

public final class HealthDisplay extends HudModule {
    private final ModeSetting unit = add(new ModeSetting("unit", "Unit", "How to show health", "Hearts", "Points"));

    public HealthDisplay() {
        super("health_display", "Health Display", "Health and absorption as a coloured bar", Category.HUD, "heart");
    }

    @Override public boolean hasContent() { return mc.thePlayer != null || previewContent(); }
    private boolean previewContent() { return false; }
    @Override public float width(boolean preview) { return 96; }
    @Override public float height(boolean preview) { return 23; }

    @Override protected void draw(float partialTicks, boolean preview) {
        float health = preview ? 14.0f : mc.thePlayer.getHealth();
        float max = preview ? 20.0f : mc.thePlayer.getMaxHealth();
        float absorption = preview ? 4.0f : mc.thePlayer.getAbsorptionAmount();
        float fraction = max <= 0 ? 0 : Math.max(0, Math.min(1, health / max));
        float healthFraction = max <= 0 ? 0 : Math.max(0, Math.min(1, health / max));
        int color = healthFraction > 0.5f ? Colors.mix(Theme.WARNING, Theme.SUCCESS, (healthFraction - 0.5f) * 2)
                : Colors.mix(Theme.DANGER, Theme.WARNING, healthFraction * 2);
        String number = unit.is("Hearts") ? String.format("%.1f", (health + absorption) / 2.0f) + " h"
                : String.format("%.1f", health + absorption) + " pt";
        text(number, 6, 4, textColor.argb());
        Render2D.rounded(6, 16, 84, 3, 1.5f, 0x80000000);
        Render2D.rounded(6, 16, 84 * fraction, 3, 1.5f, color);
        if (absorption > 0) {
            float absorptionWidth = 84 * Math.max(0, Math.min(1 - fraction, absorption / max));
            Render2D.rounded(6 + 84 * fraction, 16, absorptionWidth, 3, 1.5f, 0xFFB9A2FF);
        }
    }
}

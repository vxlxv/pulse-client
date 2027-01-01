package dev.pulse.client.modules.extra;

import net.minecraft.block.material.Material;
import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import net.minecraft.potion.Potion;

public final class AirTimer extends HudModule {
    public AirTimer() {
        super("air_timer", "Air Timer", "Remaining breath in seconds, with a bar", Category.HUD, "waves");
    }

    @Override public boolean hasContent() {
        if (mc.thePlayer == null || mc.theWorld == null) return false;
        if (mc.thePlayer.capabilities.disableDamage) return false;
        boolean breathing = mc.thePlayer.isPotionActive(Potion.waterBreathing);
        return !AirTimerLogic.shouldHide(mc.thePlayer.isInsideOfMaterial(Material.water), mc.thePlayer.getAir(), 300, breathing);
    }
    @Override public float width(boolean preview) { return 96; }
    @Override public float height(boolean preview) { return 24; }

    @Override protected void draw(float partialTicks, boolean preview) {
        int air = preview ? 180 : mc.thePlayer.getAir();
        int seconds = AirTimerLogic.remainingSeconds(air, 300);
        text(seconds + " s", 6, 3, textColor.argb());
        double fraction = preview ? 0.6 : AirTimerLogic.fraction(air, 300);
        Render2D.rounded(6, 16, 84, 4, 2, 0x80000000);
        Render2D.rounded(6, 16, (float) (84 * fraction), 4, 2, Theme.secondary());
    }
}

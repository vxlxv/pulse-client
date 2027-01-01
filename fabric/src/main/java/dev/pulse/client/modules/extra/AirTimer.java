package dev.pulse.client.modules.extra;

import net.minecraft.tags.FluidTags;
import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import net.minecraft.world.effect.MobEffects;

public final class AirTimer extends HudModule {
    public AirTimer() {
        super("air_timer", "Air Timer", "Seconds until you run out of breath, with a bar. Respiration makes it last longer", Category.HUD, "waves");
    }

    @Override public boolean hasContent() {
        if (mc.player == null || mc.level == null) return false;
        if (mc.player.getAbilities().invulnerable) return false;
        boolean breathing = mc.player.hasEffect(MobEffects.WATER_BREATHING);
        return !AirTimerLogic.shouldHide(mc.player.isEyeInFluid(FluidTags.WATER), mc.player.getAirSupply(), mc.player.getMaxAirSupply(), breathing);
    }
    @Override public float width(boolean preview) { return 96; }
    @Override public float height(boolean preview) { return 24; }

    @Override protected void draw(float partialTicks, boolean preview) {
        int air = preview ? 180 : mc.player.getAirSupply();
        int max = preview ? 300 : mc.player.getMaxAirSupply();
        int seconds = AirTimerLogic.remainingSeconds(air, max);
        text(seconds + " s", 6, 3, textColor.argb());
        double fraction = preview ? 0.6 : AirTimerLogic.fraction(air, max);
        Render2D.rounded(6, 16, 84, 4, 2, 0x80000000);
        Render2D.rounded(6, 16, (float) (84 * fraction), 4, 2, Theme.secondary());
    }
}

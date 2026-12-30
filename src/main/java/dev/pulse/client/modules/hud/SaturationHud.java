package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.FoodStats;

import java.util.Locale;

public final class SaturationHud extends HudModule {
    private static final int MAX = 20;
    private static final float BAR = 44;

    private final BooleanSetting showValue = add(new BooleanSetting("showValue", "Show number", "", true));
    private final BooleanSetting showGain = add(new BooleanSetting("showGain", "Preview held food", "Shows how much saturation it would restore", true));
    private final ColorSetting barColor = add(new ColorSetting("barColor", "Bar colour", "", Theme.WARNING));

    public SaturationHud() {
        super("saturation_hud", "Saturation HUD", "Shows your hidden saturation, which decides when you get hungry", Category.HUD, "drumstick", 1, 2, 62, -86);
    }

    /** Saturation can never exceed the food level. */
    static float afterEating(int food, float saturation, int heal, float modifier) {
        return Math.min(Math.min(MAX, food + heal), saturation + heal * modifier * 2);
    }

    private static float saturation() { return mc.thePlayer == null ? 12.5f : mc.thePlayer.getFoodStats().getSaturationLevel(); }

    @Override public boolean hasContent() { return mc.thePlayer != null && !mc.thePlayer.capabilities.isCreativeMode; }
    @Override public float width(boolean preview) { return BAR + 19 + (showValue.on() ? 22 : 0); }
    @Override public float height(boolean preview) { return 13; }

    @Override protected void draw(float partialTicks, boolean preview) {
        float now = saturation();
        Fonts.icon("drumstick", 4, 2.5f, 8, barColor.argb());
        Render2D.rounded(15, 5, BAR, 3, 1.5f, 0x40FFFFFF);
        ItemStack held = mc.thePlayer == null ? null : mc.thePlayer.getHeldItem();
        if (showGain.on() && held != null && held.getItem() instanceof ItemFood) {
            ItemFood food = (ItemFood) held.getItem();
            FoodStats stats = mc.thePlayer.getFoodStats();
            float after = afterEating(stats.getFoodLevel(), now, food.getHealAmount(held), food.getSaturationModifier(held));
            Render2D.rounded(15, 5, BAR * after / MAX, 3, 1.5f, Colors.withAlpha(barColor.argb(), 0x70));
        }
        if (now > 0) Render2D.rounded(15, 5, Math.max(3, BAR * now / MAX), 3, 1.5f, barColor.argb());
        if (showValue.on()) text(String.format(Locale.ROOT, "%.1f", now), BAR + 19, 1, textColor.argb());
    }
}

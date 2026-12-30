package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Stacks;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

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
    static float afterEating(int food, float saturation, int heal, float gain) {
        return Math.min(Math.min(MAX, food + heal), saturation + gain);
    }

    private static float saturation() { return mc.player == null ? 12.5f : mc.player.getFoodData().getSaturationLevel(); }

    @Override public boolean hasContent() { return mc.player != null && !mc.player.getAbilities().instabuild; }
    @Override public float width(boolean preview) { return BAR + 19 + (showValue.on() ? 22 : 0); }
    @Override public float height(boolean preview) { return 13; }

    @Override protected void draw(float partialTicks, boolean preview) {
        float now = saturation();
        Fonts.icon("drumstick", 4, 2.5f, 8, barColor.argb());
        Render2D.rounded(15, 5, BAR, 3, 1.5f, 0x40FFFFFF);
        ItemStack held = mc.player == null ? null : Stacks.held(mc.player);
        FoodProperties food = held == null ? null : held.get(DataComponents.FOOD);
        if (showGain.on() && food != null && mc.player != null) {
            float after = afterEating(mc.player.getFoodData().getFoodLevel(), now, food.nutrition(), food.saturation());
            Render2D.rounded(15, 5, BAR * after / MAX, 3, 1.5f, Colors.withAlpha(barColor.argb(), 0x70));
        }
        if (now > 0) Render2D.rounded(15, 5, Math.max(3, BAR * now / MAX), 3, 1.5f, barColor.argb());
        if (showValue.on()) text(String.format(Locale.ROOT, "%.1f", now), BAR + 19, 1, textColor.argb());
    }
}

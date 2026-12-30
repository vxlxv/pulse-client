package dev.pulse.client.modules.combat;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import net.minecraft.item.ItemBow;

public final class BowCharge extends HudModule {
    private static final float FULL_TICKS = 20;
    private static final float WIDTH = 64;

    private final BooleanSetting percent = add(new BooleanSetting("percent", "Show percent", "", false));
    private final ColorSetting chargingColor = add(new ColorSetting("chargingColor", "Colour while drawing", "", Theme.WARNING));
    private final ColorSetting fullColor = add(new ColorSetting("fullColor", "Colour when fully drawn", "", Theme.SUCCESS));

    public BowCharge() {
        super("bow_charge", "Bow Charge Indicator", "Shows how far your bow is drawn and when it is at full power", Category.COMBAT, "target", 1, 1, 0, 16);
    }

    /** The same curve the game uses for the arrow's speed. */
    static float power(float ticks) {
        float drawn = ticks / FULL_TICKS;
        return Math.min(1, (drawn * drawn + drawn * 2) / 3);
    }

    private static boolean drawing() {
        return mc.thePlayer != null && mc.thePlayer.isUsingItem() && mc.thePlayer.getItemInUse() != null && mc.thePlayer.getItemInUse().getItem() instanceof ItemBow;
    }

    @Override public boolean hasContent() { return drawing(); }
    @Override public float width(boolean preview) { return WIDTH + 8 + (percent.on() ? 26 : 0); }
    @Override public float height(boolean preview) { return percent.on() ? 12 : 8; }

    @Override protected void draw(float partialTicks, boolean preview) {
        float power = drawing() ? power(mc.thePlayer.getItemInUseDuration() + partialTicks) : 0.7f;
        int color = power >= 1 ? fullColor.argb() : chargingColor.argb();
        float y = height(preview) / 2 - 1.5f;
        Render2D.rounded(4, y, WIDTH, 3, 1.5f, 0x40FFFFFF);
        Render2D.rounded(4, y, Math.max(3, WIDTH * power), 3, 1.5f, color);
        if (percent.on()) text((int) (power * 100) + "%", WIDTH + 8, 0.5f, color);
    }
}

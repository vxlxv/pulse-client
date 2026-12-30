package dev.pulse.client.modules.hud;

import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Gfx;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import net.minecraft.world.item.ItemStack;

/** Draws item icons inside HUD elements. */
public final class ItemIcons {
    static final int SIZE = 16;

    private ItemIcons() { }

    public static void draw(ItemStack stack, float x, float y) {
        Gfx.item(stack, x, y, false);
    }

    /** Remaining durability in 0..1; 1 for items that cannot break. */
    public static float condition(ItemStack stack) {
        return stack.isDamageableItem() ? 1 - stack.getDamageValue() / (float) stack.getMaxDamage() : 1;
    }

    static int conditionColor(float condition) {
        return condition > 0.5f ? Colors.mix(Theme.WARNING, Theme.SUCCESS, condition * 2 - 1) : Colors.mix(Theme.DANGER, Theme.WARNING, condition * 2);
    }

    static void bar(float x, float y, float w, float condition) {
        Render2D.rounded(x, y, w, 2, 1, 0x80000000);
        Render2D.rounded(x, y, Math.max(2, w * condition), 2, 1, conditionColor(condition));
    }
}

package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;

public final class RarityColors extends Module {
    private static RarityColors instance;

    private final NumberSetting opacity = add(new NumberSetting("opacity", "Opacity", "", 30, 10, 80, 5, "%"));

    public RarityColors() {
        super("rarity_colors", "Rarity Colors", "Colours the slots of uncommon, rare and epic items in inventories", Category.VISUAL, "gem");
        instance = this;
    }

    /** The colour of the item's rarity; white for common items. */
    public static int color(ItemStack stack) {
        switch (stack.getRarity()) {
            case UNCOMMON: return 0xFFFFFF55;
            case RARE: return 0xFF55FFFF;
            case EPIC: return 0xFFFF55FF;
            default: return 0xFFFFFFFF;
        }
    }

    /** Called before a container draws the item of a slot. */
    public static void drawBehind(ItemStack stack, int x, int y) {
        if (instance == null || !instance.isEnabled() || stack == null) return;
        int color = color(stack);
        if (color == 0xFFFFFFFF) return;
        int argb = Colors.withAlpha(color, Math.round(instance.opacity.asFloat() * 2.55f));
        GlStateManager.disableLighting();
        Gui.drawRect(x, y, x + 16, y + 16, argb);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableLighting();
    }
}

package dev.pulse.client.modules.screen;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.modules.hud.ItemIcons;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;

public final class InventoryHud extends HudModule {
    private static final int SLOT = 18;

    private final BooleanSetting slots = add(new BooleanSetting("slots", "Slot frames", "", true));
    private final BooleanSetting hideEmpty = add(new BooleanSetting("hideEmpty", "Hide when empty", "", true));

    public InventoryHud() {
        super("inventory_hud", "Inventory HUD", "Shows the 27 slots of your inventory without opening it", Category.HUD, "backpack");
    }

    @Override public boolean hasContent() {
        if (mc.thePlayer == null || mc.currentScreen instanceof GuiContainer) return false;
        if (!hideEmpty.on()) return true;
        for (int slot = 9; slot < 36; slot++) if (mc.thePlayer.inventory.mainInventory[slot] != null) return true;
        return false;
    }

    @Override public float width(boolean preview) { return SLOT * 9 + 4; }
    @Override public float height(boolean preview) { return SLOT * 3 + 4; }

    @Override protected void draw(float partialTicks, boolean preview) {
        for (int i = 0; i < 27; i++) {
            float x = 3 + i % 9 * SLOT;
            float y = 3 + i / 9 * SLOT;
            if (slots.on()) Render2D.rounded(x, y, 16, 16, 2, 0x18FFFFFF);
            ItemStack stack = mc.thePlayer == null ? null : mc.thePlayer.inventory.mainInventory[i + 9];
            if (stack == null) continue;
            ItemIcons.draw(stack, x, y);
            mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, stack, (int) x, (int) y);
            GlStateManager.disableLighting();
            GlStateManager.disableDepth();
            GlStateManager.enableBlend();
        }
    }
}

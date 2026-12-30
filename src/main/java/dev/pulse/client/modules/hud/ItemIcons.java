package dev.pulse.client.modules.hud;

import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;

/** Draws item icons inside HUD elements and restores the GL state the vanilla item renderer changes. */
public final class ItemIcons {
    static final int SIZE = 16;

    private ItemIcons() { }

    public static void draw(ItemStack stack, float x, float y) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableDepth();
        RenderHelper.enableGUIStandardItemLighting();
        Minecraft.getMinecraft().getRenderItem().renderItemAndEffectIntoGUI(stack, 0, 0);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableDepth();
        GlStateManager.enableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }

    /** Remaining durability in 0..1; 1 for items that cannot break. */
    public static float condition(ItemStack stack) {
        return stack.isItemStackDamageable() ? 1 - stack.getItemDamage() / (float) stack.getMaxDamage() : 1;
    }

    static int conditionColor(float condition) {
        return condition > 0.5f ? Colors.mix(Theme.WARNING, Theme.SUCCESS, condition * 2 - 1) : Colors.mix(Theme.DANGER, Theme.WARNING, condition * 2);
    }

    static void bar(float x, float y, float w, float condition) {
        Render2D.rounded(x, y, w, 2, 1, 0x80000000);
        Render2D.rounded(x, y, Math.max(2, w * condition), 2, 1, conditionColor(condition));
    }
}

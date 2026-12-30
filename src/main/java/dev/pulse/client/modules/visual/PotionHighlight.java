package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

public final class PotionHighlight extends Module {
    private static PotionHighlight instance;

    private final ModeSetting style = add(new ModeSetting("style", "Colour by", "", "Potion", "Good or bad"));
    private final BooleanSetting onlySplash = add(new BooleanSetting("onlySplash", "Only splash potions", "", false));
    private final NumberSetting opacity = add(new NumberSetting("opacity", "Opacity", "", 45, 10, 100, 5, "%"));

    public PotionHighlight() {
        super("potion_highlight", "Potion Highlight", "Colours the slots of potions so you find the right one quickly", Category.VISUAL, "flask-conical");
        instance = this;
    }

    /** Slot colour, or 0 for none. */
    private int color(ItemStack stack) {
        if (stack == null || stack.getItem() != Items.potionitem) return 0;
        if (onlySplash.on() && !ItemPotion.isSplash(stack.getMetadata())) return 0;
        List<PotionEffect> effects = Items.potionitem.getEffects(stack);
        if (effects == null || effects.isEmpty()) return 0;
        boolean harmful = Potion.potionTypes[effects.get(0).getPotionID()].isBadEffect();
        int rgb = style.is("Potion") ? Items.potionitem.getColorFromItemStack(stack, 0) : harmful ? Theme.DANGER : Theme.SUCCESS;
        return Colors.withAlpha(rgb, Math.round(opacity.asFloat() * 2.55f));
    }

    /** Called before a container draws the item of a slot. */
    public static void drawBehind(ItemStack stack, int x, int y) {
        if (instance == null || !instance.isEnabled()) return;
        int argb = instance.color(stack);
        if (argb == 0) return;
        GlStateManager.disableLighting();
        Gui.drawRect(x, y, x + 16, y + 16, argb);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableLighting();
    }

    @SubscribeEvent public void onHotbar(RenderGameOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR || mc.thePlayer == null || mc.playerController.isSpectator()) return;
        Render2D.setPixelScale(event.resolution.getScaleFactor());
        float x = event.resolution.getScaledWidth() / 2 - 88;
        float y = event.resolution.getScaledHeight() - 19;
        for (int slot = 0; slot < 9; slot++) {
            int argb = color(mc.thePlayer.inventory.mainInventory[slot]);
            if (argb != 0) Render2D.outline(x + slot * 20, y, 16, 16, 2, 1, Colors.withAlpha(argb, 255));
        }
    }
}

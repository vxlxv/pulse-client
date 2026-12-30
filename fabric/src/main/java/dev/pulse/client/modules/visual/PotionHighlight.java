package dev.pulse.client.modules.visual;

import dev.pulse.client.event.HudRenderEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.ScaledResolution;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Stacks;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.alchemy.PotionContents;

import java.util.Iterator;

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
        PotionContents potion = stack == null ? null : stack.get(DataComponents.POTION_CONTENTS);
        if (potion == null || onlySplash.on() && !(stack.getItem() instanceof ThrowablePotionItem)) return 0;
        Iterator<MobEffectInstance> effects = potion.getAllEffects().iterator();
        if (!effects.hasNext()) return 0;
        boolean harmful = effects.next().getEffect().value().getCategory() == MobEffectCategory.HARMFUL;
        int rgb = style.is("Potion") ? potion.getColor() : harmful ? Theme.DANGER : Theme.SUCCESS;
        return Colors.withAlpha(rgb, Math.round(opacity.asFloat() * 2.55f));
    }

    /** Called before a container draws the item of a slot. */
    public static void drawBehind(GuiGraphics graphics, ItemStack stack, int x, int y) {
        if (instance == null || !instance.isEnabled()) return;
        int argb = instance.color(stack);
        if (argb != 0) graphics.fill(x, y, x + 16, y + 16, argb);
    }

    @SubscribeEvent public void onHotbar(HudRenderEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isSpectator()) return;
        ScaledResolution resolution = new ScaledResolution();
        Render2D.setPixelScale(resolution.getScaleFactor());
        float x = mc.getWindow().getGuiScaledWidth() / 2 - 88;
        float y = mc.getWindow().getGuiScaledHeight() - 19;
        for (int slot = 0; slot < 9; slot++) {
            int argb = color(Stacks.slot(slot));
            if (argb != 0) Render2D.outline(x + slot * 20, y, 16, 16, 2, 1, Colors.withAlpha(argb, 255));
        }
    }
}

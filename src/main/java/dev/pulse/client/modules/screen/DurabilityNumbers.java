package dev.pulse.client.modules.screen;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Locale;

public final class DurabilityNumbers extends Module {
    private static DurabilityNumbers instance;

    private final ModeSetting format = add(new ModeSetting("format", "Shown as", "", "Percent", "Uses left"));
    private final NumberSetting below = add(new NumberSetting("below", "Show below", "", 100, 10, 100, 5, "%"));
    private final BooleanSetting hotbar = add(new BooleanSetting("hotbar", "In the hotbar", "", true));

    public DurabilityNumbers() {
        super("durability_numbers", "Durability Numbers", "Writes the remaining durability on tools, weapons and armour", Category.PLAYER, "percent");
        instance = this;
    }

    static String text(int left, int maximum, boolean percent) {
        if (!percent) return left < 1000 ? String.valueOf(left) : String.format(Locale.ROOT, "%.1fk", Math.floor(left / 100.0) / 10);
        return Math.max(left > 0 ? 1 : 0, left * 100 / maximum) + "%";
    }

    /** Called after a container has drawn the item of a slot. */
    public static void drawOver(ItemStack stack, int x, int y) {
        if (instance == null || !instance.isEnabled() || stack == null) return;
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        instance.write(stack, x, y);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableDepth();
        GlStateManager.enableLighting();
    }

    private void write(ItemStack stack, float x, float y) {
        if (!stack.isItemStackDamageable() || !stack.isItemDamaged()) return;
        int maximum = stack.getMaxDamage();
        int left = maximum - stack.getItemDamage();
        float share = left / (float) maximum;
        if (share * 100 > below.get()) return;
        int color = share > 0.5f ? Colors.mix(Theme.WARNING, Theme.SUCCESS, share * 2 - 1) : Colors.mix(Theme.DANGER, Theme.WARNING, share * 2);
        String text = text(left, maximum, format.is("Percent"));
        float width = Fonts.BOLD.width(text, 6);
        Render2D.rounded(x + 8 - width / 2 - 1, y - 0.5f, width + 2, 7, 2, 0xA0000000);
        Fonts.BOLD.drawCentered(text, x + 8, y - 0.5f, 6, color);
    }

    @SubscribeEvent public void onHotbar(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        float w = event.resolution.getScaledWidth();
        float h = event.resolution.getScaledHeight();
        Render2D.setPixelScale(event.resolution.getScaleFactor());
        Minecraft mc = Minecraft.getMinecraft();
        if (!hotbar.on() || mc.thePlayer == null || mc.playerController.isSpectator()) return;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.mainInventory[slot];
            if (stack != null) write(stack, (int) w / 2 - 88 + slot * 20, h - 19);
        }
    }
}

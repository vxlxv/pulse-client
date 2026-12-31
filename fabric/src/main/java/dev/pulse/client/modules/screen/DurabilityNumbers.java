package dev.pulse.client.modules.screen;

import dev.pulse.client.event.HudRenderEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Gfx;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.ScaledResolution;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Stacks;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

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
    public static void drawOver(GuiGraphics graphics, ItemStack stack, int x, int y) {
        if (instance == null || !instance.isEnabled() || stack.isEmpty()) return;
        Gfx.with(graphics, () -> instance.write(stack, x, y));
    }

    private void write(ItemStack stack, float x, float y) {
        if (!stack.isDamaged()) return;
        int maximum = stack.getMaxDamage();
        int left = maximum - stack.getDamageValue();
        float share = left / (float) maximum;
        if (share * 100 > below.get()) return;
        int color = share > 0.5f ? Colors.mix(Theme.WARNING, Theme.SUCCESS, share * 2 - 1) : Colors.mix(Theme.DANGER, Theme.WARNING, share * 2);
        String text = text(left, maximum, format.is("Percent"));
        float width = Fonts.BOLD.width(text, 6);
        Render2D.rounded(x + 8 - width / 2 - 1, y - 0.5f, width + 2, 7, 2, 0xA0000000);
        Fonts.BOLD.drawCentered(text, x + 8, y - 0.5f, 6, color);
    }

    @SubscribeEvent public void onHotbar(HudRenderEvent event) {
        ScaledResolution resolution = new ScaledResolution();
        float w = resolution.getScaledWidth();
        float h = resolution.getScaledHeight();
        Render2D.setPixelScale(resolution.getScaleFactor());
        Minecraft mc = Minecraft.getInstance();
        if (!hotbar.on() || mc.player == null || mc.player.isSpectator()) return;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = Stacks.slot(slot);
            if (stack != null) write(stack, (int) w / 2 - 88 + slot * 20, h - 19);
        }
    }
}

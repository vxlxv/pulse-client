package dev.pulse.client.modules.visual;

import dev.pulse.client.event.HudRenderEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.ScaledResolution;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Stacks;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import net.minecraft.client.Minecraft;

public final class HotbarStyle extends Module {
    private final BooleanSetting keys = add(new BooleanSetting("keys", "Key names", "The key of each slot in its corner", true));
    private final BooleanSetting frame = add(new BooleanSetting("frame", "Frame", "Around the selected slot", true));
    private final ColorSetting first = add(new ColorSetting("first", "First colour", "", Theme.PURPLE), frame::on);
    private final ColorSetting second = add(new ColorSetting("second", "Second colour", "", Theme.CYAN), frame::on);

    public HotbarStyle() {
        super("hotbar_style", "Hotbar Style", "Frames the selected hotbar slot and names the key of each slot", Category.VISUAL, "keyboard");
    }

    /** Shortened so that it fits into a slot. */
    static String label(String key) {
        String label = key.replace("Button ", "M").replace("Numpad ", "N").trim();
        return label.length() > 3 ? label.substring(0, 3) : label;
    }

    @SubscribeEvent public void onOverlay(HudRenderEvent event) {
        ScaledResolution resolution = new ScaledResolution();
        float w = resolution.getScaledWidth();
        float h = resolution.getScaledHeight();
        Render2D.setPixelScale(resolution.getScaleFactor());
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isSpectator()) return;
        int selected = Stacks.selected();
        int left = (int) w / 2 - 91;
        if (frame.on()) Render2D.outlineGradient(left - 1 + selected * 20, h - 23, 24, 23, 4, 1.5f, first.argb(), second.argb());
        if (!keys.on()) return;
        for (int slot = 0; slot < 9; slot++) {
            String key = label(mc.options.keyHotbarSlots[slot].getTranslatedKeyMessage().getString());
            Fonts.BOLD.draw(key, left + 4 + slot * 20, h - 9, 5, slot == selected ? Theme.TEXT : Theme.TEXT_MUTED);
        }
    }
}

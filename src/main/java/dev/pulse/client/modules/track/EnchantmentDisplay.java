package dev.pulse.client.modules.track;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.modules.hud.ItemIcons;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.resources.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import java.util.ArrayList;
import java.util.List;

public final class EnchantmentDisplay extends HudModule {
    private final BooleanSetting icon = add(new BooleanSetting("icon", "Item icon", "Show the held item's icon", true));

    public EnchantmentDisplay() {
        super("enchantment_display", "Enchantment Display", "Enchantments and levels on the held item", Category.HUD, "book-open");
    }

    private static ItemStack held(boolean preview) {
        ItemStack held = mc.thePlayer == null ? null : mc.thePlayer.getHeldItem();
        if (held != null && held.getEnchantmentTagList() != null) return held;
        return preview ? new ItemStack(Items.diamond_sword) : null;
    }

    @Override public boolean hasContent() { return mc.thePlayer != null && held(false) != null; }

    @Override public float width(boolean preview) {
        float width = icon.on() ? 20 : 0;
        for (String line : names(preview)) width = Math.max(width, icon.on() ? 20 + textWidth(line) : textWidth(line));
        return width + 8;
    }

    @Override public float height(boolean preview) {
        int count = names(preview).size();
        return Math.max(icon.on() ? 20 : 0, count * lineHeight() + 7);
    }

    @Override protected void draw(float partialTicks, boolean preview) {
        ItemStack stack = held(preview);
        if (stack != null && icon.on()) ItemIcons.draw(stack, 3, 3);
        float x = icon.on() ? 24 : 5;
        float y = 3;
        for (String line : names(preview)) {
            text(line, x, y, textColor.argb());
            y += lineHeight();
        }
    }

    private static List<String> names(boolean preview) {
        ItemStack stack = held(preview);
        List<String> names = new ArrayList<>();
        if (stack == null) return names;
        NBTTagList tag = stack.getEnchantmentTagList();
        if (tag == null) {
            if (preview) names.add("Sharpness V");
            return names;
        }
        for (int i = 0; i < tag.tagCount(); i++) {
            NBTTagCompound enchantment = tag.getCompoundTagAt(i);
            Enchantment value = Enchantment.getEnchantmentById(enchantment.getShort("id"));
            if (value == null) continue;
            int level = enchantment.getShort("lvl");
            names.add(I18n.format(value.getName()) + " " + TrackFormat.roman(level));
        }
        return names;
    }
}

package dev.pulse.client.modules.track;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.modules.hud.ItemIcons;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Stacks;
import dev.pulse.client.setting.BooleanSetting;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.ArrayList;
import java.util.List;

public final class EnchantmentDisplay extends HudModule {
    private final BooleanSetting icon = add(new BooleanSetting("icon", "Item icon", "Show the held item's icon", true));

    public EnchantmentDisplay() {
        super("enchantment_display", "Enchantment Display", "Enchantments and levels on the held item", Category.HUD, "book-open");
    }

    private static ItemStack held(boolean preview) {
        ItemStack held = mc.player == null ? null : Stacks.held(mc.player);
        if (held != null && !held.getEnchantments().isEmpty()) return held;
        return preview ? Stacks.worn(Items.DIAMOND_SWORD, 0.2f) : null;
    }

    @Override public boolean hasContent() { return mc.player != null && held(false) != null; }

    @Override public float width(boolean preview) {
        float width = icon.on() ? 20 : 0;
        for (EnchantmentEntry line : entries(preview)) width = Math.max(width, icon.on() ? 20 + textWidth(line.text) : textWidth(line.text));
        return width + 8;
    }

    @Override public float height(boolean preview) {
        int count = entries(preview).size();
        return Math.max(icon.on() ? 20 : 0, count * lineHeight() + 7);
    }

    @Override protected void draw(float partialTicks, boolean preview) {
        ItemStack stack = held(preview);
        if (stack != null && icon.on()) ItemIcons.draw(stack, 3, 3);
        float x = icon.on() ? 24 : 5;
        float y = 3;
        for (EnchantmentEntry line : entries(preview)) {
            text(line.text, x, y, line.curse ? Theme.DANGER : textColor.argb());
            y += lineHeight();
        }
    }

    private static List<EnchantmentEntry> entries(boolean preview) {
        ItemStack stack = held(preview);
        List<EnchantmentEntry> entries = new ArrayList<>();
        if (stack == null) return entries;
        if (stack.getEnchantments().isEmpty()) {
            if (preview) entries.add(new EnchantmentEntry("Sharpness V", false));
            return entries;
        }
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : stack.getEnchantments().entrySet()) {
            int level = entry.getIntValue();
            String text = Enchantment.getFullname(entry.getKey(), level).getString();
            entries.add(new EnchantmentEntry(text, entry.getKey().is(EnchantmentTags.CURSE)));
        }
        return entries;
    }

    private static final class EnchantmentEntry {
        final String text;
        final boolean curse;

        EnchantmentEntry(String text, boolean curse) {
            this.text = text;
            this.curse = curse;
        }
    }
}

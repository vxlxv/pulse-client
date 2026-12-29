package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class ArmorHud extends HudModule {
    private final ModeSetting layout = add(new ModeSetting("layout", "Layout", "", "Vertical", "Horizontal"));
    private final ModeSetting display = add(new ModeSetting("display", "Durability", "How to show what is left", "Percent", "Number", "Bar"));
    private final BooleanSetting held = add(new BooleanSetting("held", "Held item", "Add the item in your hand", true));
    private final BooleanSetting colored = add(new BooleanSetting("colored", "Colour by condition", "Green to red as the item wears out", true));

    private static final ItemStack[] SAMPLE = {worn(Items.diamond_helmet, 0.1f), worn(Items.diamond_chestplate, 0.35f),
            worn(Items.diamond_leggings, 0.55f), worn(Items.diamond_boots, 0.85f)};

    public ArmorHud() {
        super("armor_hud", "Armor Durability HUD", "Your armour with its remaining durability", Category.HUD, "shield", 1, 2, -120, -4);
    }

    private static ItemStack worn(Item item, float damage) { return new ItemStack(item, 1, (int) (item.getMaxDamage() * damage)); }

    private List<ItemStack> items(boolean preview) {
        List<ItemStack> items = new ArrayList<>(5);
        if (mc.thePlayer != null) {
            for (int slot = 3; slot >= 0; slot--) if (mc.thePlayer.inventory.armorInventory[slot] != null) items.add(mc.thePlayer.inventory.armorInventory[slot]);
            if (held.on() && mc.thePlayer.getHeldItem() != null) items.add(mc.thePlayer.getHeldItem());
        }
        if (items.isEmpty() && preview) for (ItemStack stack : SAMPLE) items.add(stack);
        return items;
    }

    @Override public boolean hasContent() { return !items(false).isEmpty(); }

    private String label(ItemStack stack) {
        if (display.is("Bar") || !stack.isItemStackDamageable()) return "";
        return display.is("Percent") ? Math.round(ItemIcons.condition(stack) * 100) + "%" : String.valueOf(stack.getMaxDamage() - stack.getItemDamage());
    }

    private float labelWidth(List<ItemStack> items) {
        float width = 0;
        for (ItemStack stack : items) width = Math.max(width, textWidth(label(stack)));
        return width;
    }

    private float cell(List<ItemStack> items) { return Math.max(ItemIcons.SIZE, labelWidth(items)) + 5; }

    @Override public float width(boolean preview) {
        List<ItemStack> items = items(preview);
        float labels = labelWidth(items);
        return layout.is("Horizontal") ? cell(items) * items.size() + 3 : ItemIcons.SIZE + 6 + (labels > 0 ? labels + 4 : 0);
    }

    @Override public float height(boolean preview) {
        List<ItemStack> items = items(preview);
        return layout.is("Horizontal") ? (labelWidth(items) > 0 ? 32 : 24) : items.size() * 18 + 4;
    }

    @Override protected void draw(float partialTicks, boolean preview) {
        List<ItemStack> items = items(preview);
        boolean horizontal = layout.is("Horizontal");
        float cell = cell(items);
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            float x = horizontal ? 1.5f + i * cell + (cell - ItemIcons.SIZE) / 2 : 3;
            float y = horizontal ? 3 : 3 + i * 18;
            ItemIcons.draw(stack, x, y);
            float condition = ItemIcons.condition(stack);
            int color = colored.on() ? ItemIcons.conditionColor(condition) : textColor.argb();
            String label = label(stack);
            if (!label.isEmpty()) text(label, horizontal ? x + (ItemIcons.SIZE - textWidth(label)) / 2 : x + 20, horizontal ? 20 : y + 2.5f, color);
            else if (display.is("Bar") && stack.isItemStackDamageable()) ItemIcons.bar(x + 1, y + 14, 14, condition);
        }
    }
}

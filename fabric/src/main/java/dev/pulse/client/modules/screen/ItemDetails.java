package dev.pulse.client.modules.screen;

import dev.pulse.client.event.ItemTooltipEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Stacks;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

public final class ItemDetails extends Module {
    private final BooleanSetting durability = add(new BooleanSetting("durability", "Durability", "Uses left and in total", true));
    private final BooleanSetting total = add(new BooleanSetting("total", "Total carried", "How many you have in your inventory", true));
    private final BooleanSetting repair = add(new BooleanSetting("repair", "Anvil cost", "Extra levels because of earlier work", false));
    private final BooleanSetting id = add(new BooleanSetting("id", "Item ID", "", false));

    public ItemDetails() {
        super("item_details", "Item Details", "Adds durability, amounts and technical details to item tooltips", Category.UTILITY, "info");
    }

    @SubscribeEvent public void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.itemStack;
        // With F3+H the game itself lists durability and ID.
        if (durability.on() && stack.isDamageableItem() && !event.advanced) add(event, "Durability", stack.getMaxDamage() - stack.getDamageValue() + " / " + stack.getMaxDamage());
        if (total.on() && stack.isStackable() && Minecraft.getInstance().player != null) {
            int count = 0;
            for (ItemStack other : Stacks.inventory()) {
                if (other != null && ItemStack.isSameItem(other, stack) && ItemStack.isSameItemSameComponents(other, stack)) count += other.getCount();
            }
            if (count > stack.getCount()) add(event, "In inventory", String.valueOf(count));
        }
        int repairCost = stack.getOrDefault(DataComponents.REPAIR_COST, 0);
        if (repair.on() && repairCost > 0) add(event, "Anvil cost", "+" + repairCost + " levels");
        if (id.on() && !event.advanced) event.add(ChatFormatting.DARK_GRAY + String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())));
    }

    private static void add(ItemTooltipEvent event, String label, String value) {
        event.add(ChatFormatting.DARK_GRAY + label + ": " + ChatFormatting.GRAY + value);
    }
}

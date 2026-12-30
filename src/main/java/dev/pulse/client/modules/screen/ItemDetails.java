package dev.pulse.client.modules.screen;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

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
        if (durability.on() && stack.isItemStackDamageable() && !event.showAdvancedItemTooltips) add(event, "Durability", stack.getMaxDamage() - stack.getItemDamage() + " / " + stack.getMaxDamage());
        if (total.on() && stack.isStackable() && event.entityPlayer != null) {
            int count = 0;
            for (ItemStack other : event.entityPlayer.inventory.mainInventory) {
                if (other != null && other.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(other, stack)) count += other.stackSize;
            }
            if (count > stack.stackSize) add(event, "In inventory", String.valueOf(count));
        }
        if (repair.on() && stack.getRepairCost() > 0) add(event, "Anvil cost", "+" + stack.getRepairCost() + " levels");
        if (id.on() && !event.showAdvancedItemTooltips) event.toolTip.add(EnumChatFormatting.DARK_GRAY + String.valueOf(Item.itemRegistry.getNameForObject(stack.getItem())));
    }

    private static void add(ItemTooltipEvent event, String label, String value) {
        event.toolTip.add(EnumChatFormatting.DARK_GRAY + label + ": " + EnumChatFormatting.GRAY + value);
    }
}

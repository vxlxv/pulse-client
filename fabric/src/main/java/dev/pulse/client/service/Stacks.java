package dev.pulse.client.service;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Access to items where an empty slot is null, so it cannot be mistaken for an item. */
public final class Stacks {
    public static final int MAIN = 36;
    private static final List<EquipmentSlot> ARMOR = List.of(EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD);

    private Stacks() { }

    public static ItemStack orNull(ItemStack stack) { return stack == null || stack.isEmpty() ? null : stack; }

    public static ItemStack held(LivingEntity entity) { return orNull(entity.getMainHandItem()); }

    /** 0 boots to 3 helmet. */
    public static ItemStack armor(LivingEntity entity, int slot) { return orNull(entity.getItemBySlot(ARMOR.get(slot))); }

    /** 0 to 8 is the hotbar, 9 to 35 the rest of the player's inventory. */
    public static ItemStack slot(int slot) { return orNull(Minecraft.getInstance().player.getInventory().getItem(slot)); }

    /** All 36 slots; empty ones are null. */
    public static List<ItemStack> inventory() {
        List<ItemStack> result = new ArrayList<>(MAIN);
        for (int i = 0; i < MAIN; i++) result.add(slot(i));
        return result;
    }

    public static int selected() { return Minecraft.getInstance().player.getInventory().getSelectedSlot(); }

    /** An item with the given share of its durability used up. */
    public static ItemStack worn(Item item, float damage) {
        ItemStack stack = new ItemStack(item);
        stack.setDamageValue((int) (stack.getMaxDamage() * damage));
        return stack;
    }
}

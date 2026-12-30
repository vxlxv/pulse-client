package dev.pulse.client.service;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public final class Enchants {
    private Enchants() { }

    public static int level(ItemStack stack, ResourceKey<Enchantment> enchantment) {
        for (Holder<Enchantment> holder : stack.getEnchantments().keySet()) if (holder.is(enchantment)) return stack.getEnchantments().getLevel(holder);
        return 0;
    }

    /** Sum of the levels of all enchantments. */
    public static int total(ItemStack stack) {
        int sum = 0;
        for (Holder<Enchantment> holder : stack.getEnchantments().keySet()) sum += stack.getEnchantments().getLevel(holder);
        return sum;
    }
}

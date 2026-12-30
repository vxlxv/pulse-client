package dev.pulse.client.service;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;

/** What the game knows about a piece of armour. */
public final class Armor {
    private Armor() { }

    /** Where the armour is worn, or null if the item gives no armour points. */
    public static EquipmentSlot slot(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot().isArmor() && points(stack, equippable.slot()) > 0 ? equippable.slot() : null;
    }

    public static double points(ItemStack stack, EquipmentSlot slot) { return attribute(stack, slot, true); }

    public static double toughness(ItemStack stack, EquipmentSlot slot) { return attribute(stack, slot, false); }

    private static double attribute(ItemStack stack, EquipmentSlot slot, boolean points) {
        double[] sum = {0};
        stack.forEachModifier(slot, (attribute, modifier) -> {
            if (attribute.is(points ? Attributes.ARMOR : Attributes.ARMOR_TOUGHNESS)) sum[0] += modifier.amount();
        });
        return sum[0];
    }
}

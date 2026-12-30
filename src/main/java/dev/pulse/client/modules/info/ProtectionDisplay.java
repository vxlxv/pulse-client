package dev.pulse.client.modules.info;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

import java.util.Collections;
import java.util.List;

public final class ProtectionDisplay extends TextHudModule {
    public ProtectionDisplay() {
        super("protection_display", "Armor Protection", "Ordinary attack damage absorbed by armor", Category.HUD, "shield");
    }

    @Override protected List<Line> lines(boolean preview) {
        if (mc.thePlayer == null) {
            return preview ? Collections.singletonList(new Line("ARMOR", "75%")) : Collections.<Line>emptyList();
        }
        int armor = 0;
        int epf = 0;
        for (ItemStack stack : mc.thePlayer.inventory.armorInventory) {
            if (stack == null) continue;
            if (stack.getItem() instanceof ItemArmor) armor += ((ItemArmor) stack.getItem()).damageReduceAmount;
            epf += InfoFormat.protectionPoints(EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, stack));
        }
        int percent = Math.round(InfoFormat.protectionAbsorption(armor, epf) * 100.0f);
        return Collections.singletonList(new Line("ARMOR", percent + "%"));
    }
}

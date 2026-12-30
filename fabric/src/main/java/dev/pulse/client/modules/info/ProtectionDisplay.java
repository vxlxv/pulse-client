package dev.pulse.client.modules.info;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.service.Stacks;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.Collections;
import java.util.List;

public final class ProtectionDisplay extends TextHudModule {
    private final NumberSetting damage = add(new NumberSetting("damage", "Damage of the hit", "Armour absorbs less of strong hits", 7, 1, 30, 1));

    public ProtectionDisplay() {
        super("protection_display", "Armor Protection", "Ordinary attack damage absorbed by armor", Category.HUD, "shield");
    }

    @Override protected List<Line> lines(boolean preview) {
        if (mc.player == null || mc.level == null) {
            return preview ? Collections.singletonList(new Line("ARMOR", "75%")) : Collections.<Line>emptyList();
        }
        Holder<Enchantment> protection = mc.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PROTECTION);
        int levels = 0;
        for (int slot = 0; slot < 4; slot++) {
            ItemStack stack = Stacks.armor(mc.player, slot);
            if (stack != null) levels += EnchantmentHelper.getItemEnchantmentLevel(protection, stack);
        }
        float toughness = (float) mc.player.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        int percent = Math.round(InfoFormat.protection(damage.asFloat(), mc.player.getArmorValue(), toughness, levels) * 100);
        return Collections.singletonList(new Line("ARMOR", percent + "%"));
    }
}

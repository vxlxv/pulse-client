package dev.pulse.client.modules.screen;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import net.minecraft.item.ItemFood;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Locale;

public final class FoodTooltip extends Module {
    public FoodTooltip() {
        super("food_tooltip", "Food Values", "Tooltips of food show how much hunger and saturation it restores", Category.UTILITY, "drumstick");
    }

    static float saturation(int hunger, float modifier) { return hunger * modifier * 2; }

    @SubscribeEvent public void onTooltip(ItemTooltipEvent event) {
        if (!(event.itemStack.getItem() instanceof ItemFood)) return;
        ItemFood food = (ItemFood) event.itemStack.getItem();
        int hunger = food.getHealAmount(event.itemStack);
        event.toolTip.add(EnumChatFormatting.GOLD + String.format(Locale.ROOT, "Hunger +%d", hunger));
        event.toolTip.add(EnumChatFormatting.YELLOW + String.format(Locale.ROOT, "Saturation +%.1f", saturation(hunger, food.getSaturationModifier(event.itemStack))));
    }
}

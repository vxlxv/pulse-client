package dev.pulse.client.modules.screen;

import dev.pulse.client.event.ItemTooltipEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;

import java.util.Locale;

public final class FoodTooltip extends Module {
    public FoodTooltip() {
        super("food_tooltip", "Food Values", "Tooltips of food show how much hunger and saturation it restores", Category.UTILITY, "drumstick");
    }

    @SubscribeEvent public void onTooltip(ItemTooltipEvent event) {
        FoodProperties food = event.itemStack.get(DataComponents.FOOD);
        if (food == null) return;
        event.add(ChatFormatting.GOLD + String.format(Locale.ROOT, "Hunger +%d", food.nutrition()));
        event.add(ChatFormatting.YELLOW + String.format(Locale.ROOT, "Saturation +%.1f", food.saturation()));
    }
}

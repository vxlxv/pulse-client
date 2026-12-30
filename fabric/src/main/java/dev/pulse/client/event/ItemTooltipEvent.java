package dev.pulse.client.event;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Lines may be added to the tooltip. */
public final class ItemTooltipEvent extends Event {
    public final ItemStack itemStack;
    public final List<Component> toolTip;
    public final boolean advanced;

    public ItemTooltipEvent(ItemStack itemStack, List<Component> toolTip, boolean advanced) {
        this.itemStack = itemStack;
        this.toolTip = toolTip;
        this.advanced = advanced;
    }

    /** @param text may contain formatting codes */
    public void add(String text) { toolTip.add(Component.literal(text)); }
}

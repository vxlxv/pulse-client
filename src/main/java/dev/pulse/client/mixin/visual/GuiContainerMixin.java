package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.screen.DurabilityNumbers;
import dev.pulse.client.modules.screen.InventorySearch;
import dev.pulse.client.modules.visual.PotionHighlight;
import dev.pulse.client.modules.visual.RarityColors;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiContainer.class)
public abstract class GuiContainerMixin {
    @Inject(method = "drawSlot", at = @At("HEAD"))
    private void pulse$behindItem(Slot slot, CallbackInfo ci) {
        RarityColors.drawBehind(slot.getStack(), slot.xDisplayPosition, slot.yDisplayPosition);
        PotionHighlight.drawBehind(slot.getStack(), slot.xDisplayPosition, slot.yDisplayPosition);
    }

    @Inject(method = "drawSlot", at = @At("RETURN"))
    private void pulse$overItem(Slot slot, CallbackInfo ci) {
        DurabilityNumbers.drawOver(slot.getStack(), slot.xDisplayPosition, slot.yDisplayPosition);
        InventorySearch.drawOver(slot.getStack(), slot.xDisplayPosition, slot.yDisplayPosition);
    }
}

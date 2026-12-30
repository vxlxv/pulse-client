package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.screen.InventorySearch;
import dev.pulse.client.modules.visual.PotionHighlight;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiContainer.class)
public abstract class GuiContainerMixin {
    @Inject(method = "drawSlot", at = @At("HEAD"))
    private void pulse$behindItem(Slot slot, CallbackInfo ci) { PotionHighlight.drawBehind(slot.getStack(), slot.xDisplayPosition, slot.yDisplayPosition); }

    @Inject(method = "drawSlot", at = @At("RETURN"))
    private void pulse$overItem(Slot slot, CallbackInfo ci) { InventorySearch.drawOver(slot.getStack(), slot.xDisplayPosition, slot.yDisplayPosition); }
}

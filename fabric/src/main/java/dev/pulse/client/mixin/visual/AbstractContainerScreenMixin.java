package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.screen.DurabilityNumbers;
import dev.pulse.client.modules.screen.InventorySearch;
import dev.pulse.client.modules.visual.PotionHighlight;
import dev.pulse.client.modules.visual.RarityColors;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Inject(method = "renderSlot", at = @At("HEAD"))
    private void pulse$behindSlot(GuiGraphics graphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        RarityColors.drawBehind(graphics, slot.getItem(), slot.x, slot.y);
        PotionHighlight.drawBehind(graphics, slot.getItem(), slot.x, slot.y);
    }

    @Inject(method = "renderSlot", at = @At("RETURN"))
    private void pulse$overSlot(GuiGraphics graphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        DurabilityNumbers.drawOver(graphics, slot.getItem(), slot.x, slot.y);
        InventorySearch.drawOver(graphics, slot.getItem(), slot.x, slot.y);
    }
}

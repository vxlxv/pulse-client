package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.screen.DurabilityNumbers;
import dev.pulse.client.modules.screen.InventorySearch;
import dev.pulse.client.modules.visual.PotionHighlight;
import dev.pulse.client.modules.visual.RarityColors;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The slots of a container screen are widgets now. */
@Mixin(SlotWidget.class)
public abstract class AbstractContainerScreenMixin extends AbstractWidget {
    @Shadow @Final private Slot slot;

    private AbstractContainerScreenMixin(int x, int y, int width, int height, Component message) { super(x, y, width, height, message); }

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
    private void pulse$behindSlot(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (slot.isActive()) RarityColors.drawBehind(graphics, slot.getItem(), getX() + 1, getY() + 1);
        if (slot.isActive()) PotionHighlight.drawBehind(graphics, slot.getItem(), getX() + 1, getY() + 1);
    }

    @Inject(method = "extractWidgetRenderState", at = @At("RETURN"))
    private void pulse$overSlot(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (slot.isActive()) DurabilityNumbers.drawOver(graphics, slot.getItem(), getX() + 1, getY() + 1);
        if (slot.isActive()) InventorySearch.drawOver(graphics, slot.getItem(), getX() + 1, getY() + 1);
    }
}

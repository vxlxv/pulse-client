package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.screen.DropProtection;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.item.EntityItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityPlayerSP.class)
public abstract class EntityPlayerSPMixin {
    @Inject(method = "dropOneItem", at = @At("HEAD"), cancellable = true)
    private void pulse$protectDrop(boolean dropAll, CallbackInfoReturnable<EntityItem> cir) { if (DropProtection.holdsBack(((EntityPlayerSP) (Object) this).getHeldItem())) cir.setReturnValue(null); }
}

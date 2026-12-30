package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.cosmetics.Cape;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    @Inject(method = "getLocationCape", at = @At("RETURN"), cancellable = true)
    private void pulse$cape(CallbackInfoReturnable<ResourceLocation> cir) { cir.setReturnValue(Cape.replace(this, cir.getReturnValue())); }
}

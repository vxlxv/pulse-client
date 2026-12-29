package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.visual.ParticleControl;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityFX;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EffectRenderer.class)
public abstract class EffectRendererMixin {
    @Inject(method = "addEffect", at = @At("HEAD"), cancellable = true)
    private void pulse$filterParticle(EntityFX effect, CallbackInfo ci) {
        if (!ParticleControl.allows(effect)) ci.cancel();
    }
}

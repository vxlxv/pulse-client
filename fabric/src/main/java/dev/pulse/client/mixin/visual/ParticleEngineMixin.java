package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.visual.ParticleControl;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void pulse$filter(Particle particle, CallbackInfo ci) { if (!ParticleControl.allows(particle)) ci.cancel(); }
}

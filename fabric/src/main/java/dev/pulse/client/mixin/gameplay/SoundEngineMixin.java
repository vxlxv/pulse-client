package dev.pulse.client.mixin.gameplay;

import dev.pulse.client.event.EventBus;
import dev.pulse.client.event.PlaySoundEvent;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {
    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void pulse$filter(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        if (EventBus.INSTANCE.post(new PlaySoundEvent(sound.getIdentifier().getPath())).isCanceled()) cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
    }
}

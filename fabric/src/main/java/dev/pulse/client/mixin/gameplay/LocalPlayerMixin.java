package dev.pulse.client.mixin.gameplay;

import dev.pulse.client.modules.screen.DropProtection;
import dev.pulse.client.service.Stacks;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Inject(method = "drop(Z)Z", at = @At("HEAD"), cancellable = true)
    private void pulse$protect(boolean all, CallbackInfoReturnable<Boolean> cir) {
        if (DropProtection.holdsBack(Stacks.orNull(((LocalPlayer) (Object) this).getMainHandItem()))) cir.setReturnValue(false);
    }
}

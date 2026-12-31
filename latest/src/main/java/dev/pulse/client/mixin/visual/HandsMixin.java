package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.pulse.client.modules.visual.OldAnimations;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FirstPersonHandsAndItems.class)
public abstract class HandsMixin {
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getItemSwapScale(F)F"))
    private float pulse$steadyHand(float scale) { return OldAnimations.swapScale(scale); }
}

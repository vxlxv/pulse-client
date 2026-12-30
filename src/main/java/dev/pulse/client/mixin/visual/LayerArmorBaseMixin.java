package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.scene.HideArmor;
import dev.pulse.client.modules.visual.EnchantmentGlint;
import dev.pulse.client.modules.visual.OldAnimations;
import net.minecraft.client.renderer.entity.layers.LayerArmorBase;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LayerArmorBase.class)
public abstract class LayerArmorBaseMixin {
    @Inject(method = "shouldCombineTextures", at = @At("HEAD"), cancellable = true)
    private void pulse$redArmor(CallbackInfoReturnable<Boolean> cir) { if (OldAnimations.redArmor()) cir.setReturnValue(true); }

    @ModifyArg(method = "renderGlint", index = 0, at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V"))
    private float pulse$glintRed(float value) { return EnchantmentGlint.armor(0, value); }

    @ModifyArg(method = "renderGlint", index = 1, at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V"))
    private float pulse$glintGreen(float value) { return EnchantmentGlint.armor(1, value); }

    @ModifyArg(method = "renderGlint", index = 2, at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V"))
    private float pulse$glintBlue(float value) { return EnchantmentGlint.armor(2, value); }

    @Inject(method = "renderLayer", at = @At("HEAD"), cancellable = true)
    private void pulse$hideArmor(EntityLivingBase wearer, float limbSwing, float limbSwingAmount, float partialTicks, float age, float headYaw, float headPitch, float scale, int slot, CallbackInfo ci) {
        if (HideArmor.hides(wearer, slot)) ci.cancel();
    }
}

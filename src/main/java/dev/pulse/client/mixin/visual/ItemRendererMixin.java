package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.scene.HandPosition;
import dev.pulse.client.modules.visual.LowFire;
import dev.pulse.client.modules.visual.OldAnimations;
import net.minecraft.client.renderer.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @ModifyArg(method = "renderFireInFirstPerson", index = 1, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GlStateManager;translate(FFF)V"))
    private float pulse$lowerFire(float y) { return y - LowFire.drop(); }

    @ModifyArg(method = "renderFireInFirstPerson", index = 3, at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V"))
    private float pulse$fadeFire(float alpha) { return alpha * LowFire.opacity(); }

    @Unique private float pulse$partialTicks;

    @Inject(method = "renderItemInFirstPerson", at = @At("HEAD"))
    private void pulse$begin(float partialTicks, CallbackInfo ci) { pulse$partialTicks = partialTicks; }

    @ModifyArg(method = "renderItemInFirstPerson", index = 1, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemRenderer;transformFirstPersonItem(FF)V"))
    private float pulse$swingWhileUsing(float swing) { return OldAnimations.swing(swing, pulse$partialTicks); }

    @Inject(method = "renderItemInFirstPerson", at = @At(value = "INVOKE", ordinal = 0, shift = At.Shift.AFTER, target = "Lnet/minecraft/client/renderer/GlStateManager;pushMatrix()V"))
    private void pulse$moveHand(float partialTicks, CallbackInfo ci) { HandPosition.move(); }

    @Inject(method = "transformFirstPersonItem", at = @At("RETURN"))
    private void pulse$resizeItem(float equipProgress, float swingProgress, CallbackInfo ci) { HandPosition.resize(); }
}

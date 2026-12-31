package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.pulse.client.modules.scene.ViewBobbing;
import dev.pulse.client.modules.visual.DamageTilt;
import dev.pulse.client.modules.visual.MotionBlur;
import dev.pulse.client.modules.visual.ReducedNausea;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The finished picture of the world. */
@Mixin(GameRenderer.class)
public abstract class WorldPictureMixin {
    @Inject(method = "renderLevel", at = @At("RETURN"))
    private void pulse$motionBlur(CallbackInfo ci) { MotionBlur.afterWorld(); }

    @ModifyExpressionValue(method = "renderLevel", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F"))
    private float pulse$nausea(float strength) { return strength * ReducedNausea.strength(); }

    @ModifyArg(method = "bobHurt", index = 1, at = @At(value = "INVOKE", ordinal = 2, target = "Lcom/mojang/blaze3d/vertex/PoseStack;rotateDegrees(Lcom/mojang/math/Axis;F)V"))
    private float pulse$damageTilt(float degrees) { return degrees * DamageTilt.strength(); }

    @WrapWithCondition(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private boolean pulse$bobWorld(GameRenderer renderer, CameraRenderState camera, PoseStack pose) { return ViewBobbing.camera(); }

    @WrapWithCondition(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private boolean pulse$bobHand(GameRenderer renderer, CameraRenderState camera, PoseStack pose) { return ViewBobbing.hand(); }
}

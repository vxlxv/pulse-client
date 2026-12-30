package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.pulse.client.event.EventBus;
import dev.pulse.client.event.ScreenEvent;
import dev.pulse.client.modules.scene.ViewBobbing;
import dev.pulse.client.modules.visual.DamageTilt;
import dev.pulse.client.modules.visual.MotionBlur;
import dev.pulse.client.modules.visual.ReducedNausea;
import dev.pulse.client.modules.visual.Zoom;
import dev.pulse.client.render.Gfx;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The camera and the finished picture of the world. */
@Mixin(GameRenderer.class)
public abstract class WorldPictureMixin {
    @Inject(method = "renderLevel", at = @At("RETURN"))
    private void pulse$motionBlur(DeltaTracker delta, CallbackInfo ci) { MotionBlur.afterWorld(); }

    @Inject(method = "render", at = @At(value = "INVOKE", shift = At.Shift.AFTER, target = "Lnet/minecraft/client/gui/screens/Screen;renderWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private void pulse$screen(DeltaTracker delta, boolean renderLevel, CallbackInfo ci, @Local GuiGraphics graphics) {
        Screen screen = Minecraft.getInstance().screen;
        if (screen == null) return;
        graphics.nextStratum();
        Gfx.with(graphics, () -> EventBus.INSTANCE.post(new ScreenEvent.Draw(screen)));
    }

    @ModifyReturnValue(method = "getFov", at = @At("RETURN"))
    private float pulse$zoom(float fov, Camera camera, float partialTicks, boolean world) { return world ? fov / Zoom.magnification() : fov; }

    @ModifyExpressionValue(method = "renderLevel", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F"))
    private float pulse$nausea(float strength) { return strength * ReducedNausea.strength(); }

    @ModifyArg(method = "bobHurt", at = @At(value = "INVOKE", ordinal = 2, target = "Lcom/mojang/math/Axis;rotationDegrees(F)Lorg/joml/Quaternionf;"))
    private float pulse$damageTilt(float degrees) { return degrees * DamageTilt.strength(); }

    @WrapWithCondition(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lcom/mojang/blaze3d/vertex/PoseStack;F)V"))
    private boolean pulse$bobWorld(GameRenderer renderer, PoseStack pose, float partialTicks) { return ViewBobbing.camera(); }

    @WrapWithCondition(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lcom/mojang/blaze3d/vertex/PoseStack;F)V"))
    private boolean pulse$bobHand(GameRenderer renderer, PoseStack pose, float partialTicks) { return ViewBobbing.hand(); }
}

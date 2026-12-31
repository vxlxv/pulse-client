package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.pulse.client.modules.scene.ItemSize;
import dev.pulse.client.modules.visual.FlatItems;
import dev.pulse.client.modules.visual.ItemPhysics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V", at = @At("RETURN"))
    private void pulse$airborne(ItemEntity item, ItemEntityRenderState state, float partialTicks, CallbackInfo ci) {
        ((ItemPhysics.State) state).pulse$setAirborne(!item.onGround() && !item.isInWater());
    }

    @WrapOperation(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
    private void pulse$place(PoseStack pose, float x, float y, float z, Operation<Void> original, @Local(argsOnly = true) ItemEntityRenderState state, @Local AABB model) {
        float size = ItemSize.factor();
        if (size != 1) pose.scale(size, size, size);
        if (ItemPhysics.isActive()) ItemPhysics.transform(pose, state.ageInTicks, state.bobOffset, model, ((ItemPhysics.State) state).pulse$airborne());
        else if (FlatItems.isActive()) FlatItems.transform(pose, state.ageInTicks, state.bobOffset, model, Minecraft.getInstance().gameRenderer.mainCamera().yRot());
        else original.call(pose, x, y, z);
    }

    @WrapWithCondition(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;rotate(Lcom/mojang/math/Axis;F)V"))
    private boolean pulse$turn(PoseStack pose, Axis axis, float angle) { return !ItemPhysics.isActive() && !FlatItems.isActive(); }
}

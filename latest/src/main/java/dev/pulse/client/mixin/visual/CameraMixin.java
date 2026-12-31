package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.pulse.client.modules.visual.Freelook;
import dev.pulse.client.modules.visual.Zoom;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @WrapOperation(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewYRot(F)F"))
    private float pulse$yaw(Entity entity, float partialTicks, Operation<Float> original) { return Freelook.yaw(original.call(entity, partialTicks)); }

    @WrapOperation(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewXRot(F)F"))
    private float pulse$pitch(Entity entity, float partialTicks, Operation<Float> original) { return Freelook.pitch(original.call(entity, partialTicks)); }

    @ModifyReturnValue(method = "calculateFov", at = @At("RETURN"))
    private float pulse$zoom(float fov) { return fov / Zoom.magnification(); }
}

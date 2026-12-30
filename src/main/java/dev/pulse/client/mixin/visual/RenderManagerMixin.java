package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.scene.EntityDistance;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderManager.class)
public abstract class RenderManagerMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void pulse$distance(Entity entity, ICamera camera, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) { if (EntityDistance.skips(entity, x, y, z)) cir.setReturnValue(false); }
}

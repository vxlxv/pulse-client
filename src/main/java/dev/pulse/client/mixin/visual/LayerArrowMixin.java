package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.scene.StuckArrows;
import net.minecraft.client.renderer.entity.layers.LayerArrow;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LayerArrow.class)
public abstract class LayerArrowMixin {
    @Inject(method = "doRenderLayer", at = @At("HEAD"), cancellable = true)
    private void pulse$hideArrows(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks, float age, float headYaw, float headPitch, float scale, CallbackInfo ci) {
        if (StuckArrows.hides(entity)) ci.cancel();
    }
}

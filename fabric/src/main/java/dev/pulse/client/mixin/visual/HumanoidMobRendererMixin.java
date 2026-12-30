package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.scene.HideArmor;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidMobRenderer.class)
public abstract class HumanoidMobRendererMixin {
    @Inject(method = "extractHumanoidRenderState", at = @At("RETURN"))
    private static void pulse$hideArmor(LivingEntity entity, HumanoidRenderState state, float partialTicks, ItemModelResolver items, CallbackInfo ci) { HideArmor.apply(entity, state); }
}

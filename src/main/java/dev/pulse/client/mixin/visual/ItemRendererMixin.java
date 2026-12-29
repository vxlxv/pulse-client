package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.visual.LowFire;
import net.minecraft.client.renderer.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @ModifyArg(method = "renderFireInFirstPerson", index = 1, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GlStateManager;translate(FFF)V"))
    private float pulse$lowerFire(float y) { return y - LowFire.drop(); }

    @ModifyArg(method = "renderFireInFirstPerson", index = 3, at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V"))
    private float pulse$fadeFire(float alpha) { return alpha * LowFire.opacity(); }
}

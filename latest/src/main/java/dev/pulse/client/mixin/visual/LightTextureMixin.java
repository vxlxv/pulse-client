package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.visual.Fullbright;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightTextureMixin {
    @Inject(method = "extract", at = @At("RETURN"))
    private void pulse$fullbright(LightmapRenderState state, float partialTicks, CallbackInfo ci) {
        if (!state.needsUpdate) return;
        float amount = Fullbright.ambient(0);
        if (amount > 0) state.ambientColor = state.ambientColor.lerp(new Vector3f(1), amount, new Vector3f());
    }
}

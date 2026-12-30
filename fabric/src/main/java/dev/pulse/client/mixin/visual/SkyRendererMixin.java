package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.pulse.client.modules.scene.SkyColor;
import dev.pulse.client.modules.visual.WeatherVisuals;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.SkyRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void pulse$colour(ClientLevel level, float partialTicks, Camera camera, SkyRenderState state, CallbackInfo ci) { state.skyColor = SkyColor.sky(state.skyColor); }

    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getRainLevel(F)F"))
    private float pulse$rain(float strength) { return WeatherVisuals.skyStrength(strength); }
}

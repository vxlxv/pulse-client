package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.pulse.client.modules.scene.SkyColor;
import dev.pulse.client.modules.visual.WeatherVisuals;
import dev.pulse.client.render.Tints;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AtmosphericFogEnvironment.class)
public abstract class AtmosphericFogMixin {
    @ModifyReturnValue(method = "getBaseColor", at = @At("RETURN"))
    private Vector3fc pulse$colour(Vector3fc color) { return Tints.apply(color, SkyColor::fog); }

    @ModifyExpressionValue(method = "getBaseColor", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getRainLevel(F)F"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getThunderLevel(F)F")})
    private float pulse$weather(float strength) { return WeatherVisuals.skyStrength(strength); }
}

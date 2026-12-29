package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.visual.WeatherVisuals;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderGlobal.class)
public abstract class RenderGlobalMixin {
    /** Rain hides the sun, moon and stars. */
    @Redirect(method = "renderSky(FI)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/WorldClient;getRainStrength(F)F"))
    private float pulse$celestialBodies(WorldClient world, float delta) { return WeatherVisuals.skyStrength(world.getRainStrength(delta)); }
}

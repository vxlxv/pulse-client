package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.visual.DynamicLights;
import dev.pulse.client.modules.visual.WeatherVisuals;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class WorldMixin {
    @Shadow @Final public boolean isRemote;

    /** Used to light entities. */
    @Inject(method = "getCombinedLight", at = @At("RETURN"), cancellable = true)
    private void pulse$dynamicLight(BlockPos pos, int lightValue, CallbackInfoReturnable<Integer> cir) {
        if (isRemote && DynamicLights.hasLights()) cir.setReturnValue(DynamicLights.raise(cir.getReturnValue(), pos));
    }

    @Redirect(method = {"getSunBrightnessBody", "getSkyColorBody", "getCloudColour"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getRainStrength(F)F"))
    private float pulse$rainColour(World world, float delta) { return WeatherVisuals.skyStrength(world.getRainStrength(delta)); }

    @Redirect(method = {"getSunBrightnessBody", "getSkyColorBody", "getCloudColour"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getThunderStrength(F)F"))
    private float pulse$thunderColour(World world, float delta) { return WeatherVisuals.skyStrength(world.getThunderStrength(delta)); }

    /** This counter only drives the flash; the bolt itself is an entity. */
    @ModifyVariable(method = "setLastLightningBolt", at = @At("HEAD"), argsOnly = true)
    private int pulse$noFlash(int ticks) { return ticks > 0 && WeatherVisuals.hidesFlash() ? 0 : ticks; }
}

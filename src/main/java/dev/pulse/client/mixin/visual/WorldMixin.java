package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.scene.SkyColor;
import dev.pulse.client.modules.scene.TimeChanger;
import dev.pulse.client.modules.visual.DynamicLights;
import dev.pulse.client.modules.visual.WeatherVisuals;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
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
    @Shadow @Final public WorldProvider provider;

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

    @Inject(method = "getCelestialAngle", at = @At("HEAD"), cancellable = true)
    private void pulse$timeOfDay(float partialTicks, CallbackInfoReturnable<Float> cir) {
        if (isRemote && TimeChanger.isActive()) cir.setReturnValue(provider.calculateCelestialAngle(TimeChanger.time(), partialTicks));
    }

    @Inject(method = "getSkyColorBody", at = @At("RETURN"), cancellable = true, remap = false)
    private void pulse$skyColour(Entity viewer, float partialTicks, CallbackInfoReturnable<Vec3> cir) { cir.setReturnValue(SkyColor.sky(cir.getReturnValue())); }
}

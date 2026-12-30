package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.scene.ViewBobbing;
import dev.pulse.client.modules.visual.DamageTilt;
import dev.pulse.client.modules.visual.Freelook;
import dev.pulse.client.modules.visual.Fullbright;
import dev.pulse.client.modules.visual.MotionBlur;
import dev.pulse.client.modules.visual.OldAnimations;
import dev.pulse.client.modules.visual.ReducedNausea;
import dev.pulse.client.modules.visual.WeatherVisuals;
import dev.pulse.client.modules.visual.Zoom;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Shadow @Final private int[] lightmapColors;

    /** The hand asks without the setting and keeps its size. */
    @Inject(method = "getFOVModifier", at = @At("RETURN"), cancellable = true)
    private void pulse$zoom(float partialTicks, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
        float magnification = Zoom.magnification();
        if (useFovSetting && magnification != 1) cir.setReturnValue(cir.getReturnValue() / magnification);
    }

    /** Order in vanilla: death, turn to the attacker's side, tilt, turn back. */
    @ModifyArg(method = "hurtCameraEffect", index = 0, at = @At(value = "INVOKE", ordinal = 2, target = "Lnet/minecraft/client/renderer/GlStateManager;rotate(FFFF)V"))
    private float pulse$hurtTilt(float angle) { return angle * DamageTilt.strength(); }

    @ModifyArg(method = "setupCameraTransform", index = 0, at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/renderer/GlStateManager;scale(FFF)V"))
    private float pulse$nausea(float stretch) { return 1 + (stretch - 1) * ReducedNausea.strength(); }

    @Inject(method = "updateLightmap", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;updateDynamicTexture()V"))
    private void pulse$fullbright(float partialTicks, CallbackInfo ci) { Fullbright.apply(lightmapColors); }

    @Redirect(method = "renderRainSnow", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/biome/BiomeGenBase;canRain()Z"))
    private boolean pulse$rainColumn(BiomeGenBase biome) { return biome.canRain() && !WeatherVisuals.hidesFallingIn(biome); }

    @Redirect(method = "renderRainSnow", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/biome/BiomeGenBase;getEnableSnow()Z"))
    private boolean pulse$snowColumn(BiomeGenBase biome) { return biome.getEnableSnow() && !WeatherVisuals.hidesFallingIn(biome); }

    @Redirect(method = "addRainParticles", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/WorldClient;spawnParticle(Lnet/minecraft/util/EnumParticleTypes;DDDDDD[I)V"))
    private void pulse$rainSplash(WorldClient world, EnumParticleTypes type, double x, double y, double z, double dx, double dy, double dz, int[] extra) {
        if (!WeatherVisuals.hidesRain()) world.spawnParticle(type, x, y, z, dx, dy, dz, extra);
    }

    @Redirect(method = "updateFogColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getRainStrength(F)F"))
    private float pulse$rainFog(World world, float delta) { return WeatherVisuals.skyStrength(world.getRainStrength(delta)); }

    @Redirect(method = "updateFogColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getThunderStrength(F)F"))
    private float pulse$thunderFog(World world, float delta) { return WeatherVisuals.skyStrength(world.getThunderStrength(delta)); }

    @Redirect(method = "updateCameraAndRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;setAngles(FF)V"))
    private void pulse$turn(EntityPlayerSP player, float yaw, float pitch) { if (!Freelook.turn(yaw, pitch)) player.setAngles(yaw, pitch); }

    @Inject(method = "renderWorldPass", at = @At("HEAD"))
    private void pulse$beginWorld(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) { Freelook.beginWorld(); }

    @Inject(method = "renderWorldPass", at = @At("RETURN"))
    private void pulse$endWorld(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) { Freelook.endWorld(); }

    @Inject(method = "updateCameraAndRender", at = @At(value = "INVOKE", shift = At.Shift.AFTER, target = "Lnet/minecraft/client/renderer/EntityRenderer;renderWorld(FJ)V"))
    private void pulse$afterWorld(float partialTicks, long nanoTime, CallbackInfo ci) { MotionBlur.afterWorld(); }

    @Redirect(method = "orientCamera", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getEyeHeight()F"))
    private float pulse$eyeHeight(Entity entity) { return OldAnimations.eyeHeight(entity, entity.getEyeHeight()); }

    @Shadow protected abstract void setupViewBobbing(float partialTicks);

    @Redirect(method = "setupCameraTransform", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/EntityRenderer;setupViewBobbing(F)V"))
    private void pulse$cameraBobbing(EntityRenderer renderer, float partialTicks) { if (ViewBobbing.camera()) setupViewBobbing(partialTicks); }

    @Redirect(method = "renderHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/EntityRenderer;setupViewBobbing(F)V"))
    private void pulse$handBobbing(EntityRenderer renderer, float partialTicks) { if (ViewBobbing.hand()) setupViewBobbing(partialTicks); }
}

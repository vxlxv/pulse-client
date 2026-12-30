package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.combat.HitColor;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Vanilla writes red, green, blue and strength of the hurt colour with the first four put calls. */
@Mixin(RendererLivingEntity.class)
public abstract class RendererLivingEntityMixin {
    @ModifyArg(method = "setBrightness", at = @At(value = "INVOKE", ordinal = 0, target = "Ljava/nio/FloatBuffer;put(F)Ljava/nio/FloatBuffer;", remap = false))
    private float pulse$hurtRed(float value) { return HitColor.channel(0, value); }

    @ModifyArg(method = "setBrightness", at = @At(value = "INVOKE", ordinal = 1, target = "Ljava/nio/FloatBuffer;put(F)Ljava/nio/FloatBuffer;", remap = false))
    private float pulse$hurtGreen(float value) { return HitColor.channel(1, value); }

    @ModifyArg(method = "setBrightness", at = @At(value = "INVOKE", ordinal = 2, target = "Ljava/nio/FloatBuffer;put(F)Ljava/nio/FloatBuffer;", remap = false))
    private float pulse$hurtBlue(float value) { return HitColor.channel(2, value); }

    @ModifyArg(method = "setBrightness", at = @At(value = "INVOKE", ordinal = 3, target = "Ljava/nio/FloatBuffer;put(F)Ljava/nio/FloatBuffer;", remap = false))
    private float pulse$hurtStrength(float value) { return HitColor.channel(3, value); }
}

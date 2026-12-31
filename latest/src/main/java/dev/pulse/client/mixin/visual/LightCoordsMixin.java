package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.pulse.client.modules.visual.DynamicLights;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Used to light blocks. */
@Mixin(LightCoordsUtil.class)
public abstract class LightCoordsMixin {
    @ModifyReturnValue(method = "getLightCoords(Lnet/minecraft/util/LightCoordsUtil$BrightnessGetter;Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I", at = @At("RETURN"))
    private static int pulse$dynamicLight(int light, @Local(argsOnly = true) BlockPos pos) { return DynamicLights.hasLights() ? DynamicLights.raise(light, pos) : light; }
}

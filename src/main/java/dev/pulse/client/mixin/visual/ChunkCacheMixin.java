package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.visual.DynamicLights;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.ChunkCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Light lookups while chunk sections are built, on builder threads. */
@Mixin(ChunkCache.class)
public abstract class ChunkCacheMixin {
    @Shadow public abstract IBlockState getBlockState(BlockPos pos);

    @Inject(method = "getCombinedLight", at = @At("RETURN"), cancellable = true)
    private void pulse$dynamicLight(BlockPos pos, int lightValue, CallbackInfoReturnable<Integer> cir) {
        if (!DynamicLights.hasLights() || getBlockState(pos).getBlock().isOpaqueCube()) return;
        cir.setReturnValue(DynamicLights.raise(cir.getReturnValue(), pos));
    }
}

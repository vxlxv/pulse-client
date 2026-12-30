package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.scene.BeaconBeams;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(BeaconRenderer.class)
public abstract class BeaconRendererMixin {
    @Inject(method = "extract", at = @At("RETURN"))
    private static void pulse$hideBeam(BlockEntity beacon, BeaconRenderState state, float partialTicks, Vec3 camera, CallbackInfo ci) {
        if (BeaconBeams.hides(state.blockPos.getX() + 0.5, state.blockPos.getZ() + 0.5)) state.sections = List.of();
    }
}

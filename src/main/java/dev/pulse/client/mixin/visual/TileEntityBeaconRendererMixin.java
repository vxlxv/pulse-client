package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.scene.BeaconBeams;
import net.minecraft.client.renderer.tileentity.TileEntityBeaconRenderer;
import net.minecraft.tileentity.TileEntityBeacon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TileEntityBeaconRenderer.class)
public abstract class TileEntityBeaconRendererMixin {
    @Inject(method = "renderTileEntityAt(Lnet/minecraft/tileentity/TileEntityBeacon;DDDFI)V", at = @At("HEAD"), cancellable = true)
    private void pulse$hideBeam(TileEntityBeacon beacon, double x, double y, double z, float partialTicks, int destroyStage, CallbackInfo ci) { if (BeaconBeams.hides(x, z)) ci.cancel(); }
}

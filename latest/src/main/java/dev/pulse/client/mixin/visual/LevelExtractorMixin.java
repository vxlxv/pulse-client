package dev.pulse.client.mixin.visual;

import dev.pulse.client.event.EventBus;
import dev.pulse.client.event.WorldRenderEvent;
import dev.pulse.client.modules.scene.BlockOutline;
import dev.pulse.client.render.WorldShapes;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {
    @Shadow private ClientLevel level;
    @Shadow @Final private LevelRenderState levelRenderState;

    @Inject(method = "extract", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/debug/DebugRenderer;emitGizmos(Lnet/minecraft/client/renderer/culling/Frustum;DDDF)V"))
    private void pulse$world(DeltaTracker delta, Camera camera, float partialTicks, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        WorldShapes.VIEW.set(levelRenderState.cameraRenderState.viewRotationMatrix);
        WorldShapes.PROJECTION.set(levelRenderState.cameraRenderState.projectionMatrix);
        boolean outline = ((GameRendererAccessor) mc.gameRenderer).pulse$showsOutline();
        if (outline && BlockOutline.draw(level, camera.entity(), mc.hitResult)) levelRenderState.blockOutlineRenderState = null;
        EventBus.INSTANCE.post(new WorldRenderEvent(delta.getGameTimeDeltaPartialTick(false)));
    }
}

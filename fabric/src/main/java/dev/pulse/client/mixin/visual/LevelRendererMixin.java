package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import dev.pulse.client.event.EventBus;
import dev.pulse.client.event.WorldRenderEvent;
import dev.pulse.client.modules.scene.BlockOutline;
import dev.pulse.client.modules.visual.DynamicLights;
import dev.pulse.client.render.WorldShapes;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Shadow private ClientLevel level;
    @Shadow @Final private LevelRenderState levelRenderState;

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/debug/DebugRenderer;emitGizmos(Lnet/minecraft/client/renderer/culling/Frustum;DDDF)V"))
    private void pulse$world(GraphicsResourceAllocator allocator, DeltaTracker delta, boolean outline, Camera camera, Matrix4f view, Matrix4f projection, Matrix4f culling,
                             GpuBufferSlice fog, Vector4f fogColor, boolean sky, CallbackInfo ci) {
        WorldShapes.VIEW.set(view);
        WorldShapes.PROJECTION.set(projection);

        if (outline && BlockOutline.draw(level, camera.entity(), Minecraft.getInstance().hitResult)) levelRenderState.blockOutlineRenderState = null;
        EventBus.INSTANCE.post(new WorldRenderEvent(delta.getGameTimeDeltaPartialTick(false)));
    }

    /** Used to light blocks. */
    @ModifyReturnValue(method = "getLightColor(Lnet/minecraft/client/renderer/LevelRenderer$BrightnessGetter;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I", at = @At("RETURN"))
    private static int pulse$dynamicLight(int light, LevelRenderer.BrightnessGetter getter, BlockAndTintGetter world, BlockState state, BlockPos pos) {
        return DynamicLights.hasLights() ? DynamicLights.raise(light, pos) : light;
    }
}

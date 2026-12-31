package dev.pulse.client.mixin.core;

import dev.pulse.client.event.EventBus;
import dev.pulse.client.event.TickEvent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A frame is first collected and then drawn, both on the main thread. */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "extract", at = @At("HEAD"))
    private void pulse$frameStart(DeltaTracker delta, boolean advanceGameTime, CallbackInfo ci) {
        EventBus.INSTANCE.post(new TickEvent.RenderTickEvent(TickEvent.Phase.START, delta.getGameTimeDeltaPartialTick(false)));
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void pulse$frameEnd(CallbackInfo ci) {
        EventBus.INSTANCE.post(new TickEvent.RenderTickEvent(TickEvent.Phase.END, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false)));
    }
}

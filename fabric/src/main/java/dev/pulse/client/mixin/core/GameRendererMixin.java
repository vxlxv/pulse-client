package dev.pulse.client.mixin.core;

import com.llamalad7.mixinextras.sugar.Local;
import dev.pulse.client.event.EventBus;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.hud.HudRenderer;
import dev.pulse.client.render.Gfx;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void pulse$frameStart(DeltaTracker delta, boolean renderLevel, CallbackInfo ci) {
        EventBus.INSTANCE.post(new TickEvent.RenderTickEvent(TickEvent.Phase.START, delta.getGameTimeDeltaPartialTick(false)));
    }

    /** Everything else has been collected, so this ends up on top. */
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderDeferredSubtitles()V"))
    private void pulse$overlay(DeltaTracker delta, boolean renderLevel, CallbackInfo ci, @Local GuiGraphics graphics) {
        graphics.nextStratum();
        Gfx.with(graphics, HudRenderer::drawNotifications);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void pulse$frameEnd(DeltaTracker delta, boolean renderLevel, CallbackInfo ci) {
        EventBus.INSTANCE.post(new TickEvent.RenderTickEvent(TickEvent.Phase.END, delta.getGameTimeDeltaPartialTick(false)));
    }
}

package dev.pulse.client.mixin.core;

import com.llamalad7.mixinextras.sugar.Local;
import dev.pulse.client.event.EventBus;
import dev.pulse.client.event.GuiOpenEvent;
import dev.pulse.client.event.ScreenEvent;
import dev.pulse.client.hud.HudRenderer;
import dev.pulse.client.render.Gfx;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen pulse$openScreen(Screen screen) {
        // Without a world the game replaces "no screen" by its title screen later on.
        return EventBus.INSTANCE.post(new GuiOpenEvent(screen == null && Minecraft.getInstance().level == null ? new TitleScreen() : screen)).gui;
    }

    @Inject(method = "extractRenderState", at = @At(value = "INVOKE", shift = At.Shift.AFTER, target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private void pulse$screen(DeltaTracker delta, boolean renderLevel, boolean loaded, CallbackInfo ci, @Local GuiGraphicsExtractor graphics) {
        Screen screen = Minecraft.getInstance().gui.screen();
        if (screen == null) return;
        graphics.nextStratum();
        Gfx.with(graphics, () -> EventBus.INSTANCE.post(new ScreenEvent.Draw(screen)));
    }

    /** Everything else has been collected, so this ends up on top. */
    @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractDeferredSubtitles()V"))
    private void pulse$overlay(DeltaTracker delta, boolean renderLevel, boolean loaded, CallbackInfo ci, @Local GuiGraphicsExtractor graphics) {
        graphics.nextStratum();
        Gfx.with(graphics, HudRenderer::drawNotifications);
    }
}

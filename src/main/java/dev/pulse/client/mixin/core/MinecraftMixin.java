package dev.pulse.client.mixin.core;

import dev.pulse.client.PulseClient;
import dev.pulse.client.modules.screen.IdleSaver;
import dev.pulse.client.ui.PulseScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.WorldClient;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow public WorldClient theWorld;
    @Shadow public GuiScreen currentScreen;

    @Inject(method = "createDisplay", at = @At("RETURN"))
    private void pulse$brandWindow(CallbackInfo ci) {
        Display.setTitle("Pulse Client 1.8.9");
    }

    @Inject(method = "shutdownMinecraftApplet", at = @At("HEAD"))
    private void pulse$saveOnExit(CallbackInfo ci) {
        PulseClient.onShutdown();
    }

    @Inject(method = "getLimitFramerate", at = @At("RETURN"), cancellable = true)
    private void pulse$limitWhenUnfocused(CallbackInfoReturnable<Integer> cir) {
        if (PulseClient.settings() == null) return;
        // Vanilla caps menus at 30 FPS outside a world, which makes animated screens stutter.
        if (theWorld == null && currentScreen instanceof PulseScreen) cir.setReturnValue(60);
        long lastInput = Math.max(Keyboard.getEventNanoseconds(), Mouse.getEventNanoseconds());
        cir.setReturnValue(IdleSaver.limit(cir.getReturnValue(), (System.nanoTime() - lastInput) / 1_000_000));
        if (Display.isActive() || !PulseClient.settings().limitUnfocused.on()) return;
        cir.setReturnValue(Math.min(cir.getReturnValue(), PulseClient.settings().unfocusedFps.asInt()));
    }
}

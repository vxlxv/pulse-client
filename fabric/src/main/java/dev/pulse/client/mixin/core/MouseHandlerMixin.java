package dev.pulse.client.mixin.core;

import dev.pulse.client.event.EventBus;
import dev.pulse.client.event.InputEvent;
import dev.pulse.client.event.MouseEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void pulse$button(long window, MouseButtonInfo button, int action, CallbackInfo ci) {
        if (!pulse$inGame(window)) return;
        boolean pressed = action == GLFW.GLFW_PRESS;
        if (EventBus.INSTANCE.post(new MouseEvent(button.button(), pressed, 0)).isCanceled()) ci.cancel();
        else if (pressed) EventBus.INSTANCE.post(new InputEvent.MouseInputEvent(button.button()));
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void pulse$scroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (pulse$inGame(window) && EventBus.INSTANCE.post(new MouseEvent(-1, false, vertical)).isCanceled()) ci.cancel();
    }

    @Unique
    private static boolean pulse$inGame(long window) {
        Minecraft mc = Minecraft.getInstance();
        return mc.screen == null && mc.getOverlay() == null && window == mc.getWindow().handle();
    }
}

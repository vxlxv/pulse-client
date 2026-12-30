package dev.pulse.client.mixin.gameplay;

import dev.pulse.client.event.EventBus;
import dev.pulse.client.event.ScreenEvent;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class ScreenKeyMixin {
    @Inject(method = "keyPress", cancellable = true, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;afterKeyboardAction()V"))
    private void pulse$screenKey(long window, int action, KeyEvent key, CallbackInfo ci) {
        if (EventBus.INSTANCE.post(new ScreenEvent.Key(Minecraft.getInstance().screen, key, action == GLFW.GLFW_REPEAT)).isCanceled()) ci.cancel();
    }

    @Inject(method = "charTyped", cancellable = true, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;charTyped(Lnet/minecraft/client/input/CharacterEvent;)Z"))
    private void pulse$screenText(long window, CharacterEvent typed, CallbackInfo ci) {
        if (typed.isAllowedChatCharacter() && EventBus.INSTANCE.post(new ScreenEvent.Typed(Minecraft.getInstance().screen, (char) typed.codepoint())).isCanceled()) ci.cancel();
    }
}

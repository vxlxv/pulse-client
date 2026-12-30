package dev.pulse.client.mixin.gameplay;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.pulse.client.event.EventBus;
import dev.pulse.client.event.ScreenEvent;
import dev.pulse.client.modules.visual.Freelook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class ScreenMouseMixin {
    @Inject(method = "onButton", cancellable = true, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;afterMouseAction()V"))
    private void pulse$press(long window, MouseButtonInfo button, int action, CallbackInfo ci, @Local MouseButtonEvent event) { pulse$post(event, true, ci); }

    @Inject(method = "onButton", cancellable = true, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseReleased(Lnet/minecraft/client/input/MouseButtonEvent;)Z"))
    private void pulse$release(long window, MouseButtonInfo button, int action, CallbackInfo ci, @Local MouseButtonEvent event) { pulse$post(event, false, ci); }

    @Unique
    private static void pulse$post(MouseButtonEvent event, boolean pressed, CallbackInfo ci) {
        if (EventBus.INSTANCE.post(new ScreenEvent.Click(Minecraft.getInstance().screen, event.button(), pressed, event.x(), event.y())).isCanceled()) ci.cancel();
    }

    @WrapOperation(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void pulse$freelook(LocalPlayer player, double x, double y, Operation<Void> original) {
        if (!Freelook.turn((float) x, (float) y)) original.call(player, x, y);
    }
}

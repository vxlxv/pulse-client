package dev.pulse.client.mixin.core;

import dev.pulse.client.PulseClient;
import dev.pulse.client.event.EventBus;
import dev.pulse.client.event.GuiOpenEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow public ClientLevel level;

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen pulse$openScreen(Screen screen) {
        // Without a world the game replaces "no screen" by its title screen later on.
        return EventBus.INSTANCE.post(new GuiOpenEvent(screen == null && level == null ? new TitleScreen() : screen)).gui;
    }

    @Inject(method = "destroy", at = @At("HEAD"))
    private void pulse$shutdown(CallbackInfo ci) { PulseClient.onShutdown(); }
}

package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.screen.MenuBackground;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    @ModifyArg(method = "renderTransparentBackground", index = 4, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fillGradient(IIIIII)V"))
    private int pulse$top(int color) { return MenuBackground.top(color); }

    @ModifyArg(method = "renderTransparentBackground", index = 5, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fillGradient(IIIIII)V"))
    private int pulse$bottom(int color) { return MenuBackground.bottom(color); }
}

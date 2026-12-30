package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.screen.MenuBackground;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(GuiScreen.class)
public abstract class GuiScreenMixin {
    @ModifyArg(method = "drawWorldBackground", index = 4, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;drawGradientRect(IIIIII)V"))
    private int pulse$backgroundTop(int color) { return MenuBackground.top(color); }

    @ModifyArg(method = "drawWorldBackground", index = 5, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;drawGradientRect(IIIIII)V"))
    private int pulse$backgroundBottom(int color) { return MenuBackground.bottom(color); }
}

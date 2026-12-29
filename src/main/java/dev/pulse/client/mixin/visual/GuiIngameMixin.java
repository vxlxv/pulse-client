package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.visual.PumpkinOverlay;
import dev.pulse.client.modules.visual.ReducedNausea;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiIngame.class)
public abstract class GuiIngameMixin {
    @Inject(method = "renderPumpkinOverlay", at = @At("HEAD"), cancellable = true)
    private void pulse$hidePumpkin(ScaledResolution resolution, CallbackInfo ci) {
        if (PumpkinOverlay.isHidden()) ci.cancel();
    }

    @ModifyArg(method = "renderPortal", index = 3, at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V"))
    private float pulse$portalOpacity(float alpha) { return alpha * ReducedNausea.strength(); }
}

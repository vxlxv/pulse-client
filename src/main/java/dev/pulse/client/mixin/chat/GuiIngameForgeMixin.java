package dev.pulse.client.mixin.chat;

import dev.pulse.client.modules.chat.BarsModule;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.GuiIngameForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiIngameForge.class, remap = false)
public abstract class GuiIngameForgeMixin {
    @Unique private boolean pulse$pushed;

    @Inject(method = "renderRecordOverlay", at = @At("HEAD"), cancellable = true)
    private void pulse$beforeActionBar(int width, int height, float partialTicks, CallbackInfo ci) {
        pulse$pushed = false;
        BarsModule bars = BarsModule.active();
        if (bars == null) return;
        pulse$pushed = bars.beginActionBar();
        if (!pulse$pushed) ci.cancel();
    }

    @Inject(method = "renderRecordOverlay", at = @At("RETURN"))
    private void pulse$afterActionBar(int width, int height, float partialTicks, CallbackInfo ci) {
        if (pulse$pushed) GlStateManager.popMatrix();
        pulse$pushed = false;
    }
}

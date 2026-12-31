package dev.pulse.client.mixin.core;

import dev.pulse.client.event.EventBus;
import dev.pulse.client.event.HudRenderEvent;
import dev.pulse.client.render.Gfx;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void pulse$hud(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        graphics.nextStratum();
        Gfx.with(graphics, () -> EventBus.INSTANCE.post(new HudRenderEvent(graphics.partialTicks())));
    }
}

package dev.pulse.client.mixin.core;

import dev.pulse.client.event.EventBus;
import dev.pulse.client.event.HudRenderEvent;
import dev.pulse.client.render.Gfx;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "render", at = @At("RETURN"))
    private void pulse$hud(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        graphics.nextStratum();
        Gfx.with(graphics, () -> EventBus.INSTANCE.post(new HudRenderEvent(delta.getGameTimeDeltaPartialTick(false))));
    }
}

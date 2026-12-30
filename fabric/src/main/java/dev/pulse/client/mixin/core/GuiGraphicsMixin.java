package dev.pulse.client.mixin.core;

import dev.pulse.client.render.Gfx;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.state.GuiRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin implements Gfx.StateAccess {
    @Shadow @Final private GuiRenderState guiRenderState;

    @Override public GuiRenderState pulse$state() { return guiRenderState; }
}

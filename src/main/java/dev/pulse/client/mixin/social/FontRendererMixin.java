package dev.pulse.client.mixin.social;

import dev.pulse.client.modules.social.StreamMode;
import net.minecraft.client.gui.FontRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Masks private text at the last step, which covers name tags, chat, tab list, scoreboard and other mods. */
@Mixin(FontRenderer.class)
public abstract class FontRendererMixin {
    @ModifyVariable(method = "renderString", at = @At("HEAD"), argsOnly = true)
    private String pulse$maskDrawn(String text) { return StreamMode.filter(text); }

    @ModifyVariable(method = "getStringWidth", at = @At("HEAD"), argsOnly = true)
    private String pulse$maskMeasured(String text) { return StreamMode.filter(text); }
}

package dev.pulse.client.mixin.social;

import dev.pulse.client.modules.social.StreamMode;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

@Mixin(DebugScreenOverlay.class)
public abstract class DebugScreenOverlayMixin {
    @ModifyVariable(method = "renderLines", at = @At("HEAD"), argsOnly = true)
    private List<String> pulse$hidePosition(List<String> lines) { return StreamMode.debugLines(lines); }
}

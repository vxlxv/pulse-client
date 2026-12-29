package dev.pulse.client.mixin.chat;

import dev.pulse.client.modules.chat.ScoreboardModule;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.scoreboard.ScoreObjective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiIngame.class)
public abstract class GuiIngameMixin {
    @Inject(method = "renderScoreboard", at = @At("HEAD"), cancellable = true)
    private void pulse$replaceScoreboard(ScoreObjective objective, ScaledResolution resolution, CallbackInfo ci) {
        if (ScoreboardModule.replacesVanilla()) ci.cancel();
    }
}

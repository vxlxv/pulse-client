package dev.pulse.client.mixin.social;

import dev.pulse.client.modules.social.TabListModule;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GuiPlayerTabOverlay.class)
public abstract class GuiPlayerTabOverlayMixin {
    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void pulse$markFriends(NetworkPlayerInfo info, CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(TabListModule.decorate(cir.getReturnValue(), info.getGameProfile().getName()));
    }

    @Inject(method = "drawPing", at = @At("HEAD"), cancellable = true)
    private void pulse$numericPing(int width, int x, int y, NetworkPlayerInfo info, CallbackInfo ci) {
        if (TabListModule.drawPing(x + width, y, info.getResponseTime())) ci.cancel();
    }

    @Inject(method = "renderPlayerlist", at = @At("RETURN"))
    private void pulse$playerCount(int width, Scoreboard scoreboard, ScoreObjective objective, CallbackInfo ci) {
        TabListModule.drawCount(width);
    }

    @ModifyConstant(method = "renderPlayerlist", constant = @Constant(intValue = 20))
    private int pulse$rows(int vanilla) { return TabListModule.rows(); }

    @ModifyConstant(method = "renderPlayerlist", constant = @Constant(intValue = 80))
    private int pulse$limit(int vanilla) { return TabListModule.limit(); }
}

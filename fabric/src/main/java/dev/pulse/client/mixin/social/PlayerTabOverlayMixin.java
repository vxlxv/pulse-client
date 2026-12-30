package dev.pulse.client.mixin.social;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.pulse.client.modules.social.TabListModule;
import dev.pulse.client.render.Gfx;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {
    @ModifyReturnValue(method = "getNameForDisplay", at = @At("RETURN"))
    private Component pulse$markFriends(Component shown, PlayerInfo info) { return TabListModule.decorate(shown, info.getProfile().name()); }

    @Inject(method = "renderPingIcon", at = @At("HEAD"), cancellable = true)
    private void pulse$numericPing(GuiGraphics graphics, int width, int x, int y, PlayerInfo info, CallbackInfo ci) {
        Gfx.with(graphics, () -> { if (TabListModule.drawPing(x + width, y, info.getLatency())) ci.cancel(); });
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void pulse$playerCount(GuiGraphics graphics, int width, Scoreboard scoreboard, Objective objective, CallbackInfo ci) {
        Gfx.with(graphics, () -> TabListModule.drawCount(width));
    }

    @ModifyConstant(method = "render", constant = @Constant(intValue = 20))
    private int pulse$rows(int vanilla) { return TabListModule.rows(); }

    @ModifyConstant(method = "getPlayerInfos", constant = @Constant(longValue = 80))
    private long pulse$limit(long vanilla) { return TabListModule.limit(); }
}

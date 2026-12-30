package dev.pulse.client.mixin.chat;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.pulse.client.event.EventBus;
import dev.pulse.client.event.HudBackgroundEvent;
import dev.pulse.client.event.HudElementEvent;
import dev.pulse.client.modules.chat.BarsModule;
import dev.pulse.client.modules.chat.ChatState;
import dev.pulse.client.modules.chat.ChatStyle;
import dev.pulse.client.modules.chat.ScoreboardModule;
import dev.pulse.client.modules.social.StreamMode;
import dev.pulse.client.modules.visual.PumpkinOverlay;
import dev.pulse.client.modules.visual.ReducedNausea;
import dev.pulse.client.render.Gfx;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.contextualbar.ContextualBarRenderer;
import net.minecraft.client.gui.contextualbar.ExperienceBarRenderer;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lets modules hide, move or replace parts of the game's own HUD. */
@Mixin(Gui.class)
public abstract class GuiElementsMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void pulse$background(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.hideGui && !(mc.screen instanceof LevelLoadingScreen)) Gfx.with(graphics, () -> EventBus.INSTANCE.post(new HudBackgroundEvent()));
    }

    @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void pulse$scoreboard(GuiGraphics graphics, Objective objective, CallbackInfo ci) { if (ScoreboardModule.replacesVanilla()) ci.cancel(); }

    @Inject(method = "renderChat", at = @At("HEAD"), cancellable = true)
    private void pulse$chat(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) { if (StreamMode.hidesChat()) ci.cancel(); }

    @WrapMethod(method = "renderBossOverlay")
    private void pulse$bossBar(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
        BarsModule bars = BarsModule.active();
        Gfx.with(graphics, () -> {
            if (bars != null && !bars.beginBossBar()) return;
            original.call(graphics, delta);
            if (bars != null) Gfx.pop();
        });
    }

    @WrapMethod(method = "renderOverlayMessage")
    private void pulse$actionBar(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
        BarsModule bars = BarsModule.active();
        Gfx.with(graphics, () -> {
            if (bars != null && !bars.beginActionBar()) return;
            original.call(graphics, delta);
            if (bars != null) Gfx.pop();
        });
    }

    @WrapOperation(method = "onDisconnected", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;clearMessages(Z)V"))
    private void pulse$keepChat(ChatComponent chat, boolean sent, Operation<Void> original) {
        ChatStyle style = ChatState.activeStyle();
        if (style == null || !style.keep.on()) original.call(chat, sent);
    }

    @Inject(method = "renderTextureOverlay", at = @At("HEAD"), cancellable = true)
    private void pulse$pumpkin(GuiGraphics graphics, Identifier texture, float opacity, CallbackInfo ci) {
        if (texture.getPath().contains("pumpkinblur") && PumpkinOverlay.isHidden()) ci.cancel();
    }

    @ModifyVariable(method = {"renderPortalOverlay", "renderConfusionOverlay"}, at = @At("HEAD"), argsOnly = true)
    private float pulse$nausea(float strength) { return strength * ReducedNausea.strength(); }

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void pulse$crosshair(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) { if (HudElementEvent.hides(graphics, HudElementEvent.Element.CROSSHAIR)) ci.cancel(); }

    @Inject(method = "renderItemHotbar", at = @At("HEAD"), cancellable = true)
    private void pulse$hotbar(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) { if (HudElementEvent.hides(graphics, HudElementEvent.Element.HOTBAR)) ci.cancel(); }

    @Inject(method = "renderArmor", at = @At("HEAD"), cancellable = true)
    private static void pulse$armor(GuiGraphics graphics, Player player, int y, int rows, int height, int x, CallbackInfo ci) { if (HudElementEvent.hides(graphics, HudElementEvent.Element.ARMOR)) ci.cancel(); }

    @Inject(method = "renderHearts", at = @At("HEAD"), cancellable = true)
    private void pulse$health(GuiGraphics graphics, Player player, int x, int y, int height, int regenerating, float maximum, int health, int shown, int absorption, boolean blinking, CallbackInfo ci) { if (HudElementEvent.hides(graphics, HudElementEvent.Element.HEALTH)) ci.cancel(); }

    @Inject(method = "renderFood", at = @At("HEAD"), cancellable = true)
    private void pulse$food(GuiGraphics graphics, Player player, int y, int x, CallbackInfo ci) { if (HudElementEvent.hides(graphics, HudElementEvent.Element.FOOD)) ci.cancel(); }

    @Inject(method = "renderAirBubbles", at = @At("HEAD"), cancellable = true)
    private void pulse$air(GuiGraphics graphics, Player player, int hearts, int y, int x, CallbackInfo ci) { if (HudElementEvent.hides(graphics, HudElementEvent.Element.AIR)) ci.cancel(); }

    @Inject(method = "renderVehicleHealth", at = @At("HEAD"), cancellable = true)
    private void pulse$mounthealth(GuiGraphics graphics, CallbackInfo ci) { if (HudElementEvent.hides(graphics, HudElementEvent.Element.MOUNT_HEALTH)) ci.cancel(); }

    @WrapWithCondition(method = "renderHotbarAndDecorations", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;renderBackground(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V")})
    private boolean pulse$experienceBar(ContextualBarRenderer bar, GuiGraphics graphics, DeltaTracker delta) {
        return !(bar instanceof ExperienceBarRenderer) || !HudElementEvent.hides(graphics, HudElementEvent.Element.EXPERIENCE);
    }

    @WrapWithCondition(method = "renderHotbarAndDecorations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;renderExperienceLevel(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;I)V"))
    private boolean pulse$experienceLevel(GuiGraphics graphics, Font font, int level) { return !HudElementEvent.hides(graphics, HudElementEvent.Element.EXPERIENCE); }
}

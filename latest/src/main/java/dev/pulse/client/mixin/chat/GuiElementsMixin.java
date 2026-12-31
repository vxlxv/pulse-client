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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.client.gui.contextualbar.ExperienceBar;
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
@Mixin(Hud.class)
public abstract class GuiElementsMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void pulse$background(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.gui.hud.isHidden() && !(mc.gui.screen() instanceof LevelLoadingScreen)) Gfx.with(graphics, () -> EventBus.INSTANCE.post(new HudBackgroundEvent()));
    }

    @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void pulse$scoreboard(GuiGraphicsExtractor graphics, Objective objective, CallbackInfo ci) { if (ScoreboardModule.replacesVanilla()) ci.cancel(); }

    @Inject(method = "extractChat", at = @At("HEAD"), cancellable = true)
    private void pulse$chat(GuiGraphicsExtractor graphics, CallbackInfo ci) { if (StreamMode.hidesChat()) ci.cancel(); }

    @WrapMethod(method = "extractBossOverlay")
    private void pulse$bossBar(GuiGraphicsExtractor graphics, Operation<Void> original) {
        BarsModule bars = BarsModule.active();
        Gfx.with(graphics, () -> {
            if (bars != null && !bars.beginBossBar()) return;
            original.call(graphics);
            if (bars != null) Gfx.pop();
        });
    }

    @WrapMethod(method = "extractOverlayMessage")
    private void pulse$actionBar(GuiGraphicsExtractor graphics, Operation<Void> original) {
        BarsModule bars = BarsModule.active();
        Gfx.with(graphics, () -> {
            if (bars != null && !bars.beginActionBar()) return;
            original.call(graphics);
            if (bars != null) Gfx.pop();
        });
    }

    @WrapOperation(method = "onDisconnected", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;clearMessages(Z)V"))
    private void pulse$keepChat(ChatComponent chat, boolean sent, Operation<Void> original) {
        ChatStyle style = ChatState.activeStyle();
        if (style == null || !style.keep.on()) original.call(chat, sent);
    }

    @Inject(method = "extractTextureOverlay", at = @At("HEAD"), cancellable = true)
    private void pulse$pumpkin(GuiGraphicsExtractor graphics, Identifier texture, float opacity, CallbackInfo ci) {
        if (texture.getPath().contains("pumpkinblur") && PumpkinOverlay.isHidden()) ci.cancel();
    }

    @ModifyVariable(method = {"extractPortalOverlay", "extractConfusionOverlay"}, at = @At("HEAD"), argsOnly = true)
    private float pulse$nausea(float strength) { return strength * ReducedNausea.strength(); }

    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    private void pulse$crosshair(GuiGraphicsExtractor graphics, CallbackInfo ci) { if (HudElementEvent.hides(graphics, HudElementEvent.Element.CROSSHAIR)) ci.cancel(); }

    @Inject(method = "extractItemHotbar", at = @At("HEAD"), cancellable = true)
    private void pulse$hotbar(GuiGraphicsExtractor graphics, CallbackInfo ci) { if (HudElementEvent.hides(graphics, HudElementEvent.Element.HOTBAR)) ci.cancel(); }

    @Inject(method = "extractArmor", at = @At("HEAD"), cancellable = true)
    private static void pulse$armor(GuiGraphicsExtractor graphics, Player player, int y, int rows, int height, int x, CallbackInfo ci) { if (HudElementEvent.hides(graphics, HudElementEvent.Element.ARMOR)) ci.cancel(); }

    @Inject(method = "extractHearts", at = @At("HEAD"), cancellable = true)
    private void pulse$health(GuiGraphicsExtractor graphics, Player player, int x, int y, int height, int regenerating, float maximum, int health, int shown, int absorption, boolean blinking, CallbackInfo ci) { if (HudElementEvent.hides(graphics, HudElementEvent.Element.HEALTH)) ci.cancel(); }

    @Inject(method = "extractFood", at = @At("HEAD"), cancellable = true)
    private void pulse$food(GuiGraphicsExtractor graphics, Player player, int y, int x, CallbackInfo ci) { if (HudElementEvent.hides(graphics, HudElementEvent.Element.FOOD)) ci.cancel(); }

    @Inject(method = "extractAirBubbles", at = @At("HEAD"), cancellable = true)
    private void pulse$air(GuiGraphicsExtractor graphics, Player player, int hearts, int y, int x, CallbackInfo ci) { if (HudElementEvent.hides(graphics, HudElementEvent.Element.AIR)) ci.cancel(); }

    @Inject(method = "extractVehicleHealth", at = @At("HEAD"), cancellable = true)
    private void pulse$mounthealth(GuiGraphicsExtractor graphics, CallbackInfo ci) { if (HudElementEvent.hides(graphics, HudElementEvent.Element.MOUNT_HEALTH)) ci.cancel(); }

    @WrapWithCondition(method = "extractHotbarAndDecorations", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V")})
    private boolean pulse$experienceBar(ContextualBar bar, GuiGraphicsExtractor graphics) {
        return !(bar instanceof ExperienceBar) || !HudElementEvent.hides(graphics, HudElementEvent.Element.EXPERIENCE);
    }

    @WrapWithCondition(method = "extractHotbarAndDecorations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractExperienceLevel(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;I)V"))
    private boolean pulse$experienceLevel(GuiGraphicsExtractor graphics, Font font, int level) { return !HudElementEvent.hides(graphics, HudElementEvent.Element.EXPERIENCE); }
}

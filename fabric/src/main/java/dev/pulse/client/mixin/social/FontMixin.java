package dev.pulse.client.mixin.social;

import dev.pulse.client.modules.social.StreamMode;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Masks private text at the last step, which covers name tags, chat, tab list, scoreboard and other mods. */
@Mixin(Font.class)
public abstract class FontMixin {
    @Shadow public abstract int width(FormattedCharSequence text);

    @ModifyVariable(method = {"prepareText(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;", "width(Ljava/lang/String;)I"}, at = @At("HEAD"), argsOnly = true)
    private String pulse$maskText(String text) { return StreamMode.filter(text); }

    @ModifyVariable(method = {"prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;", "width(Lnet/minecraft/util/FormattedCharSequence;)I"}, at = @At("HEAD"), argsOnly = true)
    private FormattedCharSequence pulse$maskSequence(FormattedCharSequence text) { return StreamMode.filter(text); }

    @Inject(method = "width(Lnet/minecraft/network/chat/FormattedText;)I", at = @At("HEAD"), cancellable = true)
    private void pulse$measureMasked(FormattedText text, CallbackInfoReturnable<Integer> cir) {
        if (StreamMode.isMasking() && text instanceof Component component) cir.setReturnValue(width(component.getVisualOrderText()));
    }
}

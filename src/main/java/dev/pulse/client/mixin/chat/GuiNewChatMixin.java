package dev.pulse.client.mixin.chat;

import dev.pulse.client.modules.chat.ChatState;
import dev.pulse.client.modules.chat.ChatStyle;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.util.IChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(GuiNewChat.class)
public abstract class GuiNewChatMixin {
    @Redirect(method = "setChatLine", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiUtilRenderComponents;splitText(Lnet/minecraft/util/IChatComponent;ILnet/minecraft/client/gui/FontRenderer;ZZ)Ljava/util/List;"))
    private List<IChatComponent> pulse$layout(IChatComponent message, int width, FontRenderer font, boolean keepSpaces, boolean forceColor) {
        return ChatState.isReady() ? ChatState.layout(message, width, font) : GuiUtilRenderComponents.splitText(message, width, font, keepSpaces, forceColor);
    }

    @ModifyConstant(method = "setChatLine", constant = @Constant(intValue = 100))
    private int pulse$history(int vanilla) { return ChatState.historyLimit(); }

    @Inject(method = "getChatScale", at = @At("RETURN"), cancellable = true)
    private void pulse$scale(CallbackInfoReturnable<Float> cir) {
        ChatStyle style = ChatState.activeStyle();
        if (style != null) cir.setReturnValue(style.scale.asFloat());
    }

    @Inject(method = "getChatWidth", at = @At("RETURN"), cancellable = true)
    private void pulse$width(CallbackInfoReturnable<Integer> cir) {
        ChatStyle style = ChatState.activeStyle();
        if (style != null) cir.setReturnValue(style.width.asInt());
    }

    /** The first rectangle in drawChat is the line background; its alpha carries vanilla's fade-out. */
    @ModifyArg(method = "drawChat", index = 4, at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/gui/GuiNewChat;drawRect(IIIII)V"))
    private int pulse$background(int color) {
        ChatStyle style = ChatState.activeStyle();
        if (style == null) return color;
        int alpha = (style.background.argb() >>> 24) * Math.min(127, color >>> 24) / 127;
        return alpha << 24 | style.background.argb() & 0xFFFFFF;
    }

    @Redirect(method = "drawChat", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;FFI)I"))
    private int pulse$text(FontRenderer font, String text, float x, float y, int color) {
        ChatStyle style = ChatState.activeStyle();
        if (style == null) return font.drawStringWithShadow(text, x, y, color);
        return font.drawString(text, x, y, color & 0xFF000000 | style.text.argb() & 0xFFFFFF, style.shadow.on());
    }
}

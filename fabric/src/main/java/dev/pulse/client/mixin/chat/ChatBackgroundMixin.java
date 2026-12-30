package dev.pulse.client.mixin.chat;

import dev.pulse.client.modules.chat.ChatState;
import dev.pulse.client.modules.chat.ChatStyle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Colours the background of the lines, which starts four pixels left of the text. Its alpha carries the game's fade-out. */
@Mixin(targets = {"net.minecraft.client.gui.components.ChatComponent$DrawingBackgroundGraphicsAccess", "net.minecraft.client.gui.components.ChatComponent$DrawingFocusedGraphicsAccess"})
public abstract class ChatBackgroundMixin {
    @ModifyVariable(method = "fill", at = @At("HEAD"), argsOnly = true, ordinal = 4)
    private int pulse$background(int color, int x1, int y1, int x2, int y2, int same) {
        ChatStyle style = ChatState.activeStyle();
        if (style == null || x1 != -4) return color;
        int alpha = (style.background.argb() >>> 24) * Math.min(127, color >>> 24) / 127;
        return alpha << 24 | style.background.argb() & 0xFFFFFF;
    }
}

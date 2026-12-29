package dev.pulse.client.mixin.chat;

import dev.pulse.client.modules.chat.ChatState;
import dev.pulse.client.modules.chat.ChatStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiNewChat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Minecraft.class)
public abstract class MinecraftChatMixin {
    /** Vanilla clears the chat whenever the title screen opens. F3+D still clears it. */
    @Redirect(method = "displayGuiScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiNewChat;clearChatMessages()V"))
    private void pulse$keepChat(GuiNewChat chat) {
        ChatStyle style = ChatState.activeStyle();
        if (style == null || !style.keep.on()) chat.clearChatMessages();
    }
}

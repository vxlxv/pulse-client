package dev.pulse.client.mixin.chat;

import net.minecraft.client.GuiMessage;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(ChatComponent.class)
public interface ChatComponentAccessor {
    @Accessor("allMessages") List<GuiMessage> pulse$history();
    @Accessor("trimmedMessages") List<GuiMessage.Line> pulse$drawn();
    @Accessor("chatScrollbarPos") int pulse$scroll();
    @Invoker("getScale") double pulse$scale();
    @Invoker("getWidth") int pulse$width();
    @Invoker("getLineHeight") int pulse$lineHeight();
}

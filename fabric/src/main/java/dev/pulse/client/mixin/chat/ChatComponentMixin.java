package dev.pulse.client.mixin.chat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.pulse.client.modules.chat.ChatState;
import dev.pulse.client.modules.chat.ChatStyle;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import java.util.List;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {
    @WrapOperation(method = "addMessageToDisplayQueue", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/GuiMessage;splitLines(Lnet/minecraft/client/gui/Font;I)Ljava/util/List;"))
    private List<FormattedCharSequence> pulse$layout(GuiMessage message, Font font, int width, Operation<List<FormattedCharSequence>> original) {
        return ChatState.isReady() ? ChatState.layout(message.content(), width, font) : original.call(message, font, width);
    }

    @ModifyConstant(method = {"addMessageToDisplayQueue", "addMessageToQueue"}, constant = @Constant(intValue = 100))
    private int pulse$history(int vanilla) { return ChatState.historyLimit(); }

    @ModifyReturnValue(method = "getScale", at = @At("RETURN"))
    private double pulse$scale(double vanilla) {
        ChatStyle style = ChatState.activeStyle();
        return style == null ? vanilla : style.scale.get();
    }

    @ModifyReturnValue(method = "getWidth()I", at = @At("RETURN"))
    private int pulse$width(int vanilla) {
        ChatStyle style = ChatState.activeStyle();
        return style == null ? vanilla : style.width.asInt();
    }
}

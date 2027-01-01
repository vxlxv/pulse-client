package dev.pulse.client.modules.chat;

import dev.pulse.client.mixin.chat.GuiChatAccessor;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class ChatEmotes extends Module {
    private static final String[][] EMOTES = {
        {":heart:", "\u2764"}, {":star:", "\u2605"}, {":smile:", "\u263a"}, {":sad:", "\u2639"}, {":skull:", "\u2620"}, {":sword:", "\u2694"},
        {":check:", "\u2714"}, {":x:", "\u2716"}, {":right:", "\u2192"}, {":left:", "\u2190"}, {":up:", "\u2191"}, {":down:", "\u2193"},
        {":note:", "\u266b"}, {":sun:", "\u2600"}, {":snow:", "\u2744"}, {":flower:", "\u2740"}, {":crown:", "\u265b"}, {":shrug:", "\u00af\\_(\u30c4)_/\u00af"}
    };

    public ChatEmotes() {
        super("chat_emotes", "Chat Emotes", "Turns codes such as :heart:, :star:, :skull:, :check: and :shrug: into symbols while you type", Category.SOCIAL, "smile");
    }

    static String replace(String typed) {
        String text = typed;
        for (String[] emote : EMOTES) text = text.replace(emote[0], emote[1]);
        return text;
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        if (!(screen instanceof GuiChat)) return;
        GuiTextField input = ((GuiChatAccessor) screen).pulse$input();
        if (input == null) return;
        String text = replace(input.getText());
        if (!text.equals(input.getText())) input.setText(text);
    }
}

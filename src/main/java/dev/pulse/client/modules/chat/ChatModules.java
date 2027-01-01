package dev.pulse.client.modules.chat;

import dev.pulse.client.module.ModuleManager;
import net.minecraftforge.common.MinecraftForge;

public final class ChatModules {
    private ChatModules() { }

    public static void register(ModuleManager modules) {
        ChatState.tabs = new ChatTabs();
        ChatState.search = new ChatSearch();
        ChatState.timestamps = new ChatTimestamps();
        ChatState.copy = new ChatCopy();
        ChatState.style = new ChatStyle();
        ChatState.compact = new CompactChat();
        ChatState.words = new ChatWordFilter();
        ChatState.mentions = new ChatMentions();
        ChatState.whispers = new WhisperAlert();
        ChatState.joins = new HideJoinMessages();
        modules.register(ChatState.tabs);
        modules.register(ChatState.timestamps);
        modules.register(ChatState.search);
        modules.register(ChatState.copy);
        modules.register(ChatState.style);
        modules.register(ChatState.compact);
        modules.register(ChatState.words);
        modules.register(ChatState.mentions);
        modules.register(ChatState.whispers);
        modules.register(ChatState.joins);
        modules.register(new ChatCalculator());
        modules.register(new ChatEmotes());
        modules.register(new ScoreboardModule());
        modules.register(new BarsModule());
        // Shared by three modules, so it is always subscribed and checks which of them are enabled.
        MinecraftForge.EVENT_BUS.register(new ChatOverlay());
    }
}

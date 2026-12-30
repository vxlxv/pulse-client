package dev.pulse.client.modules.chat;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;

import java.util.Locale;

public final class ChatSearch extends Module {
    private String query = "";

    public ChatSearch() {
        super("chat_search", "Chat Search", "Search field below the open chat that filters earlier messages", Category.SOCIAL, "search");
    }

    @Override protected void onDisable() { setQuery(""); }

    String query() { return query; }

    void setQuery(String text) {
        if (text.equals(query)) return;
        query = text;
        ChatState.refresh();
    }

    boolean accepts(String plain) { return query.isEmpty() || plain.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)); }
}

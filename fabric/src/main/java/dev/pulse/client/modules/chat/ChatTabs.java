package dev.pulse.client.modules.chat;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.Setting;
import dev.pulse.client.setting.TextSetting;

import java.util.ArrayList;
import java.util.List;

public final class ChatTabs extends Module {
    private final TextSetting custom = add(new TextSetting("custom", "Own tabs", "Name = text; Name = /regex/   For example: Guild = Guild >; Trade = /wts|wtb/", "", 300));

    private List<ChatFilter> filters = build("");
    private int selected;

    public ChatTabs() {
        super("chat_tabs", "Chat Tabs", "Tabs below the open chat for player, system and direct messages, plus your own", Category.SOCIAL, "messages-square");
    }

    private static List<ChatFilter> build(String definitions) {
        List<ChatFilter> filters = new ArrayList<>();
        filters.add(new ChatFilter("All", ChatChannel.ALL::accepts));
        filters.add(new ChatFilter("Players", ChatChannel.PLAYERS::accepts));
        filters.add(new ChatFilter("System", ChatChannel.SYSTEM::accepts));
        filters.add(new ChatFilter("Direct", ChatChannel.DIRECT::accepts));
        filters.addAll(ChatFilter.parse(definitions));
        return filters;
    }

    @Override protected void onSettingChanged(Setting<?> setting) {
        if (setting != custom) return;
        filters = build(custom.get());
        select(0);
    }

    @Override protected void onDisable() { select(0); }

    List<ChatFilter> filters() { return filters; }
    int selected() { return selected; }

    public void select(int index) {
        if (index == selected) return;
        selected = index;
        ChatState.refresh();
    }

    boolean accepts(String plain) { return filters.get(selected).accepts(plain); }
}

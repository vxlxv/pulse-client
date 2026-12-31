package dev.pulse.client.modules.chat;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.Setting;
import dev.pulse.client.setting.TextSetting;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class ChatWordFilter extends Module {
    private final TextSetting words = add(new TextSetting("words", "Hide messages with", "Separate with ;   Text between slashes is a pattern. For example: buy now; /free (coins|gems)/", "", 300));

    private List<Predicate<String>> rules = new ArrayList<>();

    public ChatWordFilter() {
        super("chat_word_filter", "Chat Word Filter", "Hides chat messages that contain words of your choice", Category.SOCIAL, "message-square-off");
    }

    static List<Predicate<String>> parse(String text) {
        List<Predicate<String>> rules = new ArrayList<>();
        for (String part : text.split(";")) {
            Predicate<String> rule = ChatFilter.rule(part.trim());
            if (rule != null) rules.add(rule);
        }
        return rules;
    }

    boolean hides(String plain) {
        for (Predicate<String> rule : rules) if (rule.test(plain)) return true;
        return false;
    }

    @Override protected void onSettingChanged(Setting<?> setting) {
        if (setting != words) return;
        rules = parse(words.get());
        if (isEnabled()) ChatState.refresh();
    }

    @Override protected void onEnable() { ChatState.refresh(); }
    @Override protected void onDisable() { ChatState.refresh(); }
}

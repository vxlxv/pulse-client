package dev.pulse.client.modules.chat;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;

public final class CompactChat extends Module {
    private final NumberSetting seconds = add(new NumberSetting("seconds", "Within", "Later repeats get a line of their own", 60, 5, 600, 5, " s"));

    private String last = "";
    private long lastTime;
    private int count;

    public CompactChat() {
        super("compact_chat", "Compact Chat", "Joins repeated messages into one line with a number behind it", Category.SOCIAL, "layers");
    }

    @Override protected void onDisable() { last = ""; }

    /** Registers a new message and returns how often it has been sent in a row. */
    int arrived(String plain, long now) {
        count = plain.equals(last) && !plain.trim().isEmpty() && now - lastTime <= seconds.get() * 1000 ? count + 1 : 1;
        last = plain;
        lastTime = now;
        return count;
    }
}

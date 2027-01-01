package dev.pulse.client.modules.chat;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;

import java.util.regex.Pattern;

public final class HideJoinMessages extends Module {
    private static final Pattern JOIN = Pattern.compile("^(?:\\[[^\\]]*\\] ?)*\\w{1,16} (?:joined|left) the (?:game|lobby|server)[.!]?$|^\\[[+-]\\] ?(?:\\[[^\\]]*\\] ?)*\\w{1,16}$|^\\w{1,16} hat das Spiel (?:betreten|verlassen)[.!]?$");

    public HideJoinMessages() {
        super("hide_join_messages", "Hide Join Messages", "Leaves out the chat lines about players who join or leave", Category.SOCIAL, "user-x");
    }

    static boolean isJoinMessage(String plain) { return JOIN.matcher(plain.trim()).matches(); }

    boolean hides(String plain) { return isEnabled() && isJoinMessage(plain); }
}

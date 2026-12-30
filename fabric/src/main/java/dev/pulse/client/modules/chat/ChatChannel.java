package dev.pulse.client.modules.chat;

import java.util.regex.Pattern;

/** Best-effort sorting of chat lines. Servers format chat freely, so this follows the common conventions. */
enum ChatChannel {
    ALL, PLAYERS, SYSTEM, DIRECT;

    private static final Pattern DIRECT_LINE = Pattern.compile("^(?:(?:From|To) (?:\\[[^\\]]+\\] ?)*\\w{1,16}: |\\w{1,16} whispers(?: to you)?: |You whisper to |"
            + "\\[[^\\]]{1,40} ?-> ?[^\\]]{1,40}\\])", Pattern.CASE_INSENSITIVE);
    private static final Pattern PLAYER_LINE = Pattern.compile("^(?:<[^<>]{1,40}> |(?:[A-Za-z]{2,12} > )?(?:\\[[^\\]]{1,20}\\] ?)*\\w{1,16}(?: \\[[^\\]]{1,20}\\])* ?[:\u00bb>] )");

    static ChatChannel of(String plain) {
        if (DIRECT_LINE.matcher(plain).find()) return DIRECT;
        return PLAYER_LINE.matcher(plain).find() ? PLAYERS : SYSTEM;
    }

    boolean accepts(String plain) { return this == ALL || of(plain) == this; }
}

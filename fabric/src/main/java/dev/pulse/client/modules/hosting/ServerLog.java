package dev.pulse.client.modules.hosting;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Understands the few console lines that matter and remembers the latest ones. Used from several threads. */
final class ServerLog {
    enum Event { NONE, READY, PORT_IN_USE }

    private static final int LIMIT = 200;
    /** Newer servers mark what the game itself says in the chat. */
    private static final Pattern LINE = Pattern.compile("^\\[[^]]*] \\[[^]]*/([A-Z]+)]: (?:System chat: )?(.*)$");
    private static final Pattern PLAYER = Pattern.compile("(\\w{1,16})(?: \\(formerly known as \\w{1,16}\\))? (joined|left) the game");
    /** Players' internet addresses do not belong on the screen. */
    private static final Pattern ADDRESS = Pattern.compile("\\[?/(?:\\d{1,3}(?:\\.\\d{1,3}){3}|\\[?[0-9a-fA-F:%]*:[0-9a-fA-F:%.]*]?):\\d+]?");

    private final Deque<String> lines = new ArrayDeque<>();
    private final Set<String> players = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

    synchronized Event add(String raw) {
        Matcher line = LINE.matcher(raw);
        boolean known = line.matches();
        String text = known ? line.group(2) : raw;
        lines.add(ADDRESS.matcher(text).replaceAll(""));
        if (lines.size() > LIMIT) lines.remove();
        if (!known) return Event.NONE;
        Matcher player = PLAYER.matcher(text);
        if (player.matches()) {
            if (player.group(2).equals("joined")) players.add(player.group(1));
            else players.remove(player.group(1));
        }
        if (text.startsWith("Done (")) return Event.READY;
        return text.startsWith("**** FAILED TO BIND TO PORT") ? Event.PORT_IN_USE : Event.NONE;
    }

    synchronized void clear() {
        lines.clear();
        players.clear();
    }

    synchronized List<String> players() { return new ArrayList<>(players); }

    /** The latest lines, oldest first. */
    synchronized List<String> last(int count) {
        List<String> all = new ArrayList<>(lines);
        return all.subList(Math.max(0, all.size() - count), all.size());
    }
}

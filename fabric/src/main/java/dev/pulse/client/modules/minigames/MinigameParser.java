package dev.pulse.client.modules.minigames;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** English Hypixel wording, isolated from Minecraft so parser rules can be tested independently. */
final class MinigameParser {
    static final class ChatEvent {
        enum Type {
            NONE, PLAYER_EVENT, BED_BROKEN, BED_DESTROYED, TEAM_UPGRADE, TRAP_TRIGGERED,
            GAME_WIN, GAME_LOSS, REFILL, EPISODE
        }

        final Type type;
        final String attacker;
        final String victim;
        final String team;
        final String name;
        final boolean finalEvent;

        ChatEvent(Type type) { this(type, "", "", "", "", false); }

        ChatEvent(Type type, String attacker, String victim, String team, String name, boolean finalEvent) {
            this.type = type;
            this.attacker = attacker;
            this.victim = victim;
            this.team = team;
            this.name = name;
            this.finalEvent = finalEvent;
        }

        boolean isKillBy(String player) {
            return type == Type.PLAYER_EVENT && same(attacker, player);
        }

        boolean isDeathOf(String player) {
            return type == Type.PLAYER_EVENT && same(victim, player);
        }
    }

    private static final Pattern FORMATTING = Pattern.compile("\u00a7.");
    private static final Pattern ALLOWED = Pattern.compile("[^\\p{L}\\p{N}\\p{Punct} \\u2713\\u2717\\u2718\\u2691]");
    private static final Pattern PLAYER_KILL = Pattern.compile(
            "^([A-Za-z0-9_]{1,16})\\s+.+?\\s+by\\s+([A-Za-z0-9_]{1,16})\\.?\\s*(FINAL KILL!)?$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern PLAYER_FALL = Pattern.compile(
            "^([A-Za-z0-9_]{1,16})\\s+(?:fell|died|was killed|burned|drowned|disconnected)\\b.*?(FINAL KILL!)?$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern BED_DESTROYED = Pattern.compile(
            "^(?:BED DESTRUCTION\\s*>\\s*)?(\\w+) Bed\\b.+\\bby ([A-Za-z0-9_]{1,16})[!.]?$",
            Pattern.CASE_INSENSITIVE);
    /** "You purchased" announces the player's own items, team upgrades name the buyer. */
    private static final Pattern UPGRADE = Pattern.compile(
            "^(?!You )([A-Za-z0-9_]{1,16}) purchased (.+)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern TRAP = Pattern.compile("^(.+?) trap was set off!?$", Pattern.CASE_INSENSITIVE);
    private static final Pattern EPISODE = Pattern.compile(".*\\bEpisode\\s+(\\d+)\\b.*", Pattern.CASE_INSENSITIVE);
    private static final Pattern TIME_COLON = Pattern.compile("(\\d+):(\\d{2})");
    private static final Pattern TIME_LINE = Pattern.compile(".*\\b\\d+:\\d{2}\\b.*");
    private static final Pattern TIME_WORDS = Pattern.compile("(\\d+)m(?:\\s*(\\d+)s)?");
    private static final Pattern TIME_SECONDS = Pattern.compile("(\\d+)s");
    /** Channel, any number of level and rank tags, name, colon. Also the vanilla form with angle brackets. */
    private static final Pattern PREFIX = Pattern.compile(
            "^(?:<.*|(?:(?:Party|Guild|Officer|Co-op|Friend) > |(?:To|From) )?(?:\\[[^]]*\\]\\s*)*[A-Za-z0-9_]{1,16}(?: \\[[^]]*\\])?: .*)$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern TEAM_ROW = Pattern.compile(
            "(?i).*\\b(Red|Blue|Green|Yellow|Pink|Aqua|White|Gray|Grey|Orange)\\s*:\\s*[\u2713\u2717\u2718\\d].*");
    private static final Pattern TEAM_BED_ROW = Pattern.compile("(?i).*\\b(Red|Blue|Green|Yellow|Pink|Aqua|White|Gray|Grey|Orange)\\b.*");

    private MinigameParser() { }

    static String strip(String text) {
        if (text == null) return "";
        String plain = FORMATTING.matcher(text).replaceAll("");
        return ALLOWED.matcher(plain).replaceAll("").trim();
    }

    static ChatEvent parseChat(String raw, String ownName) {
        String line = strip(raw);
        if (line.isEmpty() || isPlayerChat(line)) return new ChatEvent(ChatEvent.Type.NONE);
        if (isWholeLine(line, "VICTORY!") || isWholeLine(line, "YOU WIN!")) {
            return new ChatEvent(ChatEvent.Type.GAME_WIN);
        }
        if (isWholeLine(line, "GAME OVER!") || isWholeLine(line, "YOU LOST!")) {
            return new ChatEvent(ChatEvent.Type.GAME_LOSS);
        }
        Matcher match = BED_DESTROYED.matcher(line);
        if (match.matches()) {
            String bed = match.group(1).trim();
            String team = bed.equalsIgnoreCase("Your") ? "Own" : teamFrom(bed);
            return new ChatEvent("Own".equals(team) ? ChatEvent.Type.BED_DESTROYED : ChatEvent.Type.BED_BROKEN,
                    match.group(2), "", team, "", false);
        }
        match = PLAYER_KILL.matcher(line);
        if (match.matches()) {
            String victim = match.group(1);
            String attacker = match.group(2);
            boolean isFinal = match.group(3) != null;
            if (isFinal && same(victim, ownName)) return new ChatEvent(ChatEvent.Type.PLAYER_EVENT, attacker, victim, "", "", true);
            return new ChatEvent(ChatEvent.Type.PLAYER_EVENT, attacker, victim, "", "", isFinal);
        }
        match = PLAYER_FALL.matcher(line);
        if (match.matches()) {
            return new ChatEvent(ChatEvent.Type.PLAYER_EVENT, "", match.group(1), "", "", match.group(2) != null);
        }
        match = UPGRADE.matcher(line);
        if (match.matches()) {
            return new ChatEvent(ChatEvent.Type.TEAM_UPGRADE, "", "", "", match.group(2).trim(), false);
        }
        match = TRAP.matcher(line);
        if (match.matches()) return new ChatEvent(ChatEvent.Type.TRAP_TRIGGERED, "", "", "", match.group(1).trim(), false);
        if (line.equalsIgnoreCase("Chest refill!") || line.equalsIgnoreCase("Refill!")) {
            return new ChatEvent(ChatEvent.Type.REFILL);
        }
        match = EPISODE.matcher(line);
        if (match.matches()) return new ChatEvent(ChatEvent.Type.EPISODE, "", "", "", match.group(1), false);
        return new ChatEvent(ChatEvent.Type.NONE);
    }

    static boolean isPlayerChat(String line) {
        return PREFIX.matcher(line).matches();
    }

    static String gameMode(String sidebarTitle) {
        String title = strip(sidebarTitle).toUpperCase(Locale.ROOT);
        if (title.contains("BED") && title.contains("WAR")) return "BEDWARS";
        if (title.contains("SKYWARS") || title.contains("SKY WARS")) return "SKYWARS";
        if (title.contains("UHC")) return "UHC";
        if (title.contains("DUELS")) return "DUELS";
        return null;
    }

    /** A team with its bed, its number of players after losing it, or its elimination. */
    static boolean isTeamRow(String line) { return TEAM_ROW.matcher(line).matches(); }

    /** The room before a game starts. */
    static boolean isWaiting(Iterable<String> lines) {
        for (String line : lines) {
            String lower = line.toLowerCase(Locale.ROOT);
            if (lower.contains("starting in") || lower.contains("waiting")) return true;
        }
        return false;
    }

    static boolean hasRunningLines(String mode, Iterable<String> lines) {
        boolean bedTeam = false;
        boolean skyPlayers = false;
        boolean duelPlayers = false;
        boolean duelTime = false;
        boolean uhcBorder = false;
        boolean uhcPlayers = false;
        for (String line : lines) {
            String lower = line.toLowerCase(Locale.ROOT);
            if (isTeamRow(line)) bedTeam = true;
            if (lower.contains("players left")) skyPlayers = true;
            if (lower.contains("opponent")) duelPlayers = true;
            if (TIME_LINE.matcher(lower).matches()) duelTime = true;
            if (lower.contains("border")) uhcBorder = true;
            if (lower.contains("players left")) uhcPlayers = true;
        }
        if (isWaiting(lines)) return false;
        if ("BEDWARS".equals(mode)) return bedTeam;
        if ("SKYWARS".equals(mode)) return skyPlayers;
        if ("DUELS".equals(mode)) return duelPlayers && duelTime;
        return "UHC".equals(mode) && uhcBorder && uhcPlayers;
    }

    static String teamFrom(String line) {
        Matcher match = TEAM_BED_ROW.matcher(line);
        return match.matches() ? match.group(1) : "";
    }

    static long parseSeconds(String line) {
        String text = strip(line);
        Matcher match = TIME_COLON.matcher(text);
        if (match.find()) return Long.parseLong(match.group(1)) * 60 + Long.parseLong(match.group(2));
        match = TIME_WORDS.matcher(text);
        if (match.find()) return Long.parseLong(match.group(1)) * 60 + (match.group(2) == null ? 0 : Long.parseLong(match.group(2)));
        match = TIME_SECONDS.matcher(text);
        return match.find() ? Long.parseLong(match.group(1)) : 0;
    }

    static boolean same(String left, String right) {
        return left != null && right != null && left.equalsIgnoreCase(right);
    }

    static boolean containsWholeName(String text, String name) {
        if (text == null || name == null || name.isEmpty()) return false;
        String lowerText = text.toLowerCase(Locale.ROOT);
        String lowerName = name.toLowerCase(Locale.ROOT);
        int from = 0;
        while (true) {
            int at = lowerText.indexOf(lowerName, from);
            if (at < 0) return false;
            int end = at + lowerName.length();
            boolean leftBoundary = at == 0 || !isNameCharacter(lowerText.charAt(at - 1));
            boolean rightBoundary = end == lowerText.length() || !isNameCharacter(lowerText.charAt(end));
            if (leftBoundary && rightBoundary) return true;
            from = at + 1;
        }
    }

    private static boolean isNameCharacter(char value) {
        return Character.isLetterOrDigit(value) || value == '_';
    }

    private static boolean isWholeLine(String line, String expected) {
        return strip(line).equalsIgnoreCase(expected);
    }
}

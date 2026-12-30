package dev.pulse.client.modules.minigames;

import java.util.LinkedHashMap;
import java.util.Map;

/** Plain game state machine, including delayed leave resolution for reconnects. */
final class GameLifecycle {
    static final long RECONNECT_GRACE_MILLIS = 3 * 60 * 1000L;

    private final Map<String, MinigameStats> totals = new LinkedHashMap<>();
    private final Map<String, MinigameStats> session = new LinkedHashMap<>();
    private final Map<String, MinigameStats> duelModes = new LinkedHashMap<>();
    private String mode;
    private String duelMode = "Duels";
    private boolean started;
    private boolean pendingLeave;
    private boolean changed;
    private String finishedMode;
    private long gameSerial;
    private long leftAt;
    private int kills;
    private int deaths;
    private int finalKills;
    private int finalDeaths;
    private int bedsBroken;

    GameLifecycle() {
        addMode("BEDWARS");
        addMode("SKYWARS");
        addMode("UHC");
        addMode("DUELS");
    }

    void observeSidebar(String foundMode, boolean running, long now) {
        tick(now);
        if (foundMode == null || !running) {
            pause(now);
            finishedMode = null;
            return;
        }
        if (finishedMode != null && finishedMode.equals(foundMode)) return;
        if (pendingLeave && mode != null && mode.equals(foundMode) && now - leftAt <= RECONNECT_GRACE_MILLIS) {
            pendingLeave = false;
            started = true;
            return;
        }
        if (started && mode != null && mode.equals(foundMode)) return;
        if (started || pendingLeave) finish(false);
        begin(foundMode);
    }

    /** The player waits for another game, so the one they left is over for them. */
    void waitingRoom() {
        if (started || pendingLeave) finish(false);
        finishedMode = null;
    }

    /** The mode while its game runs or its result is still on the screen, otherwise null. */
    String visibleMode() { return started ? mode : finishedMode; }

    void pause(long now) {
        if (started && !pendingLeave) {
            pendingLeave = true;
            leftAt = now;
            started = false;
        }
    }

    boolean tick(long now) {
        if (pendingLeave && now - leftAt > RECONNECT_GRACE_MILLIS) {
            finish(false);
            finishedMode = null;
            return true;
        }
        return false;
    }

    void chat(MinigameParser.ChatEvent event, String ownName) {
        if (event == null || event.type == MinigameParser.ChatEvent.Type.NONE) return;
        if (event.type == MinigameParser.ChatEvent.Type.GAME_WIN) {
            finish(true);
            return;
        }
        if (event.type == MinigameParser.ChatEvent.Type.GAME_LOSS) {
            finish(false);
            return;
        }
        if (!started) return;
        if (event.type == MinigameParser.ChatEvent.Type.PLAYER_EVENT) {
            if (event.isKillBy(ownName)) {
                kills++;
                if (event.finalEvent) finalKills++;
            }
            if (event.isDeathOf(ownName)) {
                deaths++;
                if (event.finalEvent) finalDeaths++;
            }
            return;
        }
        if (event.type == MinigameParser.ChatEvent.Type.BED_BROKEN && MinigameParser.same(event.attacker, ownName)) bedsBroken++;
    }

    void setDuelMode(String name) {
        if (name != null && !name.trim().isEmpty()) duelMode = name.trim();
    }

    void finish(boolean win) {
        if ((!started && !pendingLeave) || mode == null) return;
        MinigameStats accumulated = totals.get(mode);
        MinigameStats sessionStats = session.get(mode);
        apply(accumulated, win);
        apply(sessionStats, win);
        if ("DUELS".equals(mode)) {
            MinigameStats modeStats = duelModes.get(duelMode);
            if (modeStats == null) {
                modeStats = new MinigameStats();
                duelModes.put(duelMode, modeStats);
            }
            apply(modeStats, win);
        }
        started = false;
        pendingLeave = false;
        finishedMode = mode;
        changed = true;
    }

    private void begin(String foundMode) {
        if (!totals.containsKey(foundMode)) return;
        mode = foundMode;
        duelMode = "Duels";
        finishedMode = null;
        gameSerial++;
        started = true;
        pendingLeave = false;
        kills = deaths = finalKills = finalDeaths = bedsBroken = 0;
    }

    private void apply(MinigameStats stats, boolean win) {
        if (win) stats.win();
        else stats.loss();
        stats.kills += kills;
        stats.deaths += deaths;
        stats.finalKills += finalKills;
        stats.finalDeaths += finalDeaths;
        stats.bedsBroken += bedsBroken;
    }

    private void addMode(String name) {
        totals.put(name, new MinigameStats());
        session.put(name, new MinigameStats());
    }

    boolean consumeChanged() {
        boolean result = changed;
        changed = false;
        return result;
    }

    boolean started() { return started; }
    boolean pendingLeave() { return pendingLeave; }
    String mode() { return mode; }
    long gameSerial() { return gameSerial; }
    String duelMode() { return duelMode; }
    int kills() { return kills; }
    int deaths() { return deaths; }
    int finalKills() { return finalKills; }
    int finalDeaths() { return finalDeaths; }
    int bedsBroken() { return bedsBroken; }
    MinigameStats stats(String name) { return totals.get(name); }
    MinigameStats stats(String name, String scope) {
        return "This session".equals(scope) ? session.get(name) : totals.get(name);
    }
    Map<String, MinigameStats> duelModes() { return duelModes; }
    Map<String, MinigameStats> allTotals() { return totals; }

    void resetStats() {
        for (MinigameStats stats : totals.values()) stats.reset();
        for (MinigameStats stats : session.values()) stats.reset();
        for (MinigameStats stats : duelModes.values()) stats.reset();
        changed = true;
    }
}

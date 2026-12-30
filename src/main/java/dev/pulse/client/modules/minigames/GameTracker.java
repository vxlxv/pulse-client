package dev.pulse.client.modules.minigames;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.pulse.client.PulseClient;
import dev.pulse.client.config.JsonFiles;
import dev.pulse.client.mixin.gameplay.GuiIngameTitleAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.BlockPos;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Shared game state. This service is the only bridge between Minecraft events and pure game parsing/lifecycle. */
final class GameTracker {
    private static final Pattern FIRST_NUMBER = Pattern.compile("^\\s*(\\d+)\\b");
    private static final Pattern TIER_SUFFIX = Pattern.compile("\\s+(i|ii|iii|iv|v)$");
    static final class Upgrade {
        final String name;
        final boolean trap;

        Upgrade(String name, boolean trap) {
            this.name = name;
            this.trap = trap;
        }
    }

    static final class FinalKillTeam {
        final String name;
        final int color;
        int kills;

        FinalKillTeam(String name, int color) {
            this.name = name;
            this.color = color;
        }
    }

    private final Minecraft mc = Minecraft.getMinecraft();
    private final GameLifecycle lifecycle = new GameLifecycle();
    private final Map<String, List<Upgrade>> upgrades = new LinkedHashMap<>();
    private final Map<String, FinalKillTeam> teamFinalKills = new LinkedHashMap<>();
    private final List<String> teamRows = new ArrayList<>();
    private final List<String> sidebar = new ArrayList<>();
    private final Map<String, Long> timerEnds = new LinkedHashMap<>();
    private final Map<String, String> timerLabels = new LinkedHashMap<>();
    private final Map<String, String> timerSource = new LinkedHashMap<>();
    private final Set<BlockPos> chestPositions = new HashSet<>();
    private final String fileName = "minigame-stats.json";
    private String ownTeam = "";
    private String lastWorld;
    private long episodeStarted;
    private int episodeNumber;
    private int episodeLengthMinutes = 20;
    private int enabled;
    private boolean loaded;
    private boolean refillAnnounced;
    private long seenGameSerial;

    GameTracker() {
    }

    void moduleEnabled() {
        enabled++;
        if (!loaded && PulseClient.config() != null) {
            load();
            loaded = true;
        }
    }

    void moduleDisabled() {
        if (enabled > 0) enabled--;
    }

    boolean isEnabled() { return enabled > 0; }
    /** The minigame on the screen, null in lobbies and elsewhere. */
    String mode() { return lifecycle.visibleMode(); }
    String ownTeam() { return ownTeam; }
    int ownKills() { return lifecycle.kills(); }
    int ownFinalKills() { return lifecycle.finalKills(); }
    int ownBeds() { return lifecycle.bedsBroken(); }
    int ownDeaths() { return lifecycle.deaths(); }
    int ownFinalDeaths() { return lifecycle.finalDeaths(); }
    Map<String, FinalKillTeam> teamFinalKills() { return Collections.unmodifiableMap(teamFinalKills); }
    Map<String, List<Upgrade>> upgrades() { return Collections.unmodifiableMap(upgrades); }
    List<String> teamRows() { return Collections.unmodifiableList(teamRows); }
    List<String> sidebar() { return Collections.unmodifiableList(sidebar); }
    MinigameStats stats(String name) { return lifecycle.stats(name); }
    MinigameStats stats(String name, String scope) { return lifecycle.stats(name, scope); }
    Map<String, MinigameStats> duelModes() { return lifecycle.duelModes(); }
    String duelMode() { return lifecycle.duelMode(); }

    synchronized void resetStats() {
        lifecycle.resetStats();
        save();
    }

    void setEpisodeLength(int minutes) { episodeLengthMinutes = Math.max(1, minutes); }
    int episodeNumber() { return episodeNumber; }
    long episodeRemainingMillis() {
        if (episodeStarted == 0) return episodeLengthMinutes * 60L * 1000L;
        return Math.max(0, episodeLengthMinutes * 60L * 1000L - (System.currentTimeMillis() - episodeStarted));
    }
    void startEpisode() {
        episodeNumber++;
        episodeStarted = System.currentTimeMillis();
    }

    long timerSeconds(String key) {
        Long end = timerEnds.get(key);
        return end == null ? 0 : Math.max(0, (end - System.currentTimeMillis() + 999) / 1000);
    }
    boolean hasTimer(String key) { return timerEnds.containsKey(key) && timerSeconds(key) > 0; }
    String timerLabel(String key) { return timerLabels.get(key); }
    boolean refillAnnounced() { return refillAnnounced && hasTimer("refill"); }
    int refillSeconds() { return (int) timerSeconds("refill"); }
    int playersLeft() {
        for (String line : sidebar) {
            String lower = line.toLowerCase(Locale.ROOT);
            int colon = lower.indexOf(':');
            if (lower.contains("players left") && colon >= 0) {
                try {
                    Matcher number = FIRST_NUMBER.matcher(line.substring(colon + 1));
                    return number.find() ? Integer.parseInt(number.group(1)) : 0;
                } catch (NumberFormatException ignored) {
                    return 0;
                }
            }
        }
        return 0;
    }
    void clearChests() { chestPositions.clear(); }
    Set<BlockPos> chestPositions() { return Collections.unmodifiableSet(chestPositions); }
    void addChest(BlockPos pos) { chestPositions.add(pos); }

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        if (!isEnabled() || (event.type != 0 && event.type != 1) || event.message == null || mc.thePlayer == null) return;
        String line = event.message.getUnformattedText();
        MinigameParser.ChatEvent parsed = MinigameParser.parseChat(line, mc.thePlayer.getName());
        if (lifecycle.started() && parsed.type == MinigameParser.ChatEvent.Type.TEAM_UPGRADE) recordUpgrade(parsed.name);
        if (lifecycle.started() && parsed.type == MinigameParser.ChatEvent.Type.TRAP_TRIGGERED) removeTriggeredTrap(parsed.name);
        if (parsed.type == MinigameParser.ChatEvent.Type.REFILL) {
            clearChests();
            refillAnnounced = true;
        }
        if (parsed.type == MinigameParser.ChatEvent.Type.EPISODE) setEpisode(parsed.name);
        if (lifecycle.started() && parsed.type == MinigameParser.ChatEvent.Type.PLAYER_EVENT && parsed.finalEvent) {
            recordTeamFinalKill(parsed.attacker);
        }
        lifecycle.chat(parsed, mc.thePlayer.getName());
        if (lifecycle.consumeChanged()) save();
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END) return;
        long now = System.currentTimeMillis();
        String world = worldKey();
        if (world == null) {
            lifecycle.pause(now);
            if (lifecycle.tick(now)) save();
            lastWorld = null;
            return;
        }
        if (lastWorld != null && !lastWorld.equals(world)) {
            lifecycle.pause(now);
            clearChests();
        }
        lastWorld = world;
        lifecycle.tick(now);
        updateSidebar(now);
        readTitle();
        if (lifecycle.consumeChanged()) save();
    }

    private void updateSidebar(long now) {
        if (mc.theWorld == null) {
            sidebar.clear();
            lifecycle.pause(now);
            return;
        }
        Scoreboard scoreboard = mc.theWorld.getScoreboard();
        ScoreObjective objective = scoreboard.getObjectiveInDisplaySlot(1);
        if (objective == null) {
            sidebar.clear();
            lifecycle.pause(now);
            return;
        }
        String title = MinigameParser.strip(objective.getDisplayName());
        String found = MinigameParser.gameMode(title);
        sidebar.clear();
        teamRows.clear();
        List<Score> scores = new ArrayList<>(scoreboard.getSortedScores(objective));
        for (int i = scores.size() - 1; i >= Math.max(0, scores.size() - 15); i--) {
            Score score = scores.get(i);
            String name = score.getPlayerName();
            if (name == null || name.startsWith("#")) continue;
            String formatted = ScorePlayerTeam.formatPlayerName(scoreboard.getPlayersTeam(name), name);
            String line = MinigameParser.strip(formatted);
            sidebar.add(line);
            if ("BEDWARS".equals(found) && MinigameParser.isTeamRow(line)) teamRows.add(line);
        }
        boolean running = MinigameParser.hasRunningLines(found, sidebar);
        if (found != null && MinigameParser.isWaiting(sidebar)) lifecycle.waitingRoom();
        else lifecycle.observeSidebar(found, running, now);
        String mode = lifecycle.mode();
        if (!lifecycle.started() && lifecycle.pendingLeave()) return;
        if (seenGameSerial != lifecycle.gameSerial()) {
            teamFinalKills.clear();
            upgrades.clear();
            ownTeam = "";
            if ("UHC".equals(mode)) resetEpisode();
            seenGameSerial = lifecycle.gameSerial();
        }
        if ("BEDWARS".equals(mode)) ownTeam = findOwnTeam();
        parseTimers(now);
        parseDuelMode();
    }

    private void readTitle() {
        if (mc.ingameGUI == null) return;
        String title = ((GuiIngameTitleAccessor) mc.ingameGUI).pulse$title();
        String plain = MinigameParser.strip(title);
        MinigameParser.ChatEvent event = null;
        if (plain.equalsIgnoreCase("VICTORY!") || plain.equalsIgnoreCase("YOU WIN!")) {
            event = new MinigameParser.ChatEvent(MinigameParser.ChatEvent.Type.GAME_WIN);
        } else if (plain.equalsIgnoreCase("GAME OVER!") || plain.equalsIgnoreCase("YOU LOST!")) {
            event = new MinigameParser.ChatEvent(MinigameParser.ChatEvent.Type.GAME_LOSS);
        }
        if (event != null) {
            lifecycle.chat(event, mc.thePlayer == null ? "" : mc.thePlayer.getName());
            if (lifecycle.consumeChanged()) save();
        }
    }

    private void parseTimers(long now) {
        Map<String, String> observed = new LinkedHashMap<>();
        Map<String, String> labels = new LinkedHashMap<>();
        refillAnnounced = false;
        boolean nextEvent = false;
        for (String line : sidebar) {
            String lower = line.toLowerCase(Locale.ROOT);
            if (lower.contains("next event")) {
                nextEvent = true;
                continue;
            }
            if (nextEvent && lower.contains("refill")) {
                putTimer(observed, labels, "refill", "Chest refill", line);
                refillAnnounced = true;
                nextEvent = false;
            }
            if (lower.startsWith("diamond ")) putTierTimer(observed, labels, "diamond", line);
            else if (lower.startsWith("emerald ")) putTierTimer(observed, labels, "emerald", line);
            else if (lower.startsWith("bed gone")) putTimer(observed, labels, "bed_destruction", "Bed gone", line);
            else if (lower.startsWith("sudden death")) putTimer(observed, labels, "sudden_death", "Sudden Death", line);
        }
        for (String key : new ArrayList<>(timerEnds.keySet())) {
            if (!observed.containsKey(key)) {
                timerEnds.remove(key);
                timerSource.remove(key);
                timerLabels.remove(key);
            }
        }
        for (Entry<String, String> entry : observed.entrySet()) {
            String key = entry.getKey();
            String source = entry.getValue();
            if (!source.equals(timerSource.get(key))) {
                long seconds = MinigameParser.parseSeconds(source);
                if (seconds > 0) timerEnds.put(key, now + seconds * 1000L);
                timerSource.put(key, source);
            }
            timerLabels.put(key, labels.get(key));
        }
    }

    private static void putTimer(Map<String, String> values, Map<String, String> labels, String key, String label, String source) {
        if (MinigameParser.parseSeconds(source) <= 0) return;
        values.put(key, source);
        labels.put(key, label);
    }

    private static void putTierTimer(Map<String, String> values, Map<String, String> labels, String key, String line) {
        int in = line.toLowerCase(Locale.ROOT).indexOf(" in ");
        String label = in < 0 ? key : line.substring(0, in).trim();
        putTimer(values, labels, key, label, line);
    }

    private void recordUpgrade(String name) {
        boolean trap = name.toLowerCase(Locale.ROOT).contains("trap");
        List<Upgrade> list = upgrades.get("You");
        if (list == null) {
            list = new ArrayList<>();
            upgrades.put("You", list);
        }
        String type = upgradeType(name);
        if (!trap) {
            for (int i = list.size() - 1; i >= 0; i--) {
                Upgrade existing = list.get(i);
                if (!existing.trap && upgradeType(existing.name).equals(type)) list.remove(i);
            }
        }
        list.add(new Upgrade(name, trap));
    }

    private void removeTriggeredTrap(String trapName) {
        List<Upgrade> list = upgrades.get("You");
        if (list == null) return;
        for (int i = 0; i < list.size(); i++) {
            Upgrade upgrade = list.get(i);
            if (upgrade.trap && (trapName.isEmpty() || upgrade.name.toLowerCase(Locale.ROOT).startsWith(trapName.toLowerCase(Locale.ROOT)))) {
                list.remove(i);
                return;
            }
        }
    }

    private void recordTeamFinalKill(String player) {
        if (mc.theWorld == null) return;
        ScorePlayerTeam team = mc.theWorld.getScoreboard().getPlayersTeam(player);
        if (team == null) return;
        String key = team.getTeamName();
        FinalKillTeam counter = teamFinalKills.get(key);
        if (counter == null) {
            counter = new FinalKillTeam(key, MinigameTeams.colorPrefix(team.getColorPrefix()));
            teamFinalKills.put(key, counter);
        }
        counter.kills++;
    }

    private String findOwnTeam() {
        if (mc.thePlayer == null) return "";
        String ownName = mc.thePlayer.getName();
        for (String line : teamRows) {
            if (line.endsWith("YOU") || MinigameParser.containsWholeName(line, ownName)) return line;
        }
        return "";
    }

    private void parseDuelMode() {
        for (String line : sidebar) {
            String lower = line.toLowerCase(Locale.ROOT);
            if (lower.startsWith("mode:")) lifecycle.setDuelMode(line.substring(line.indexOf(':') + 1).trim());
        }
    }

    private void setEpisode(String episode) {
        try {
            episodeNumber = Integer.parseInt(episode);
            episodeStarted = System.currentTimeMillis();
        } catch (NumberFormatException ignored) {
            resetEpisode();
        }
    }

    private void resetEpisode() {
        episodeNumber = 0;
        episodeStarted = 0;
    }

    private String worldKey() {
        if (mc.theWorld == null) return null;
        return mc.theWorld.provider.getDimensionName() + ":" + mc.theWorld.provider.getDimensionId()
                + ":" + System.identityHashCode(mc.theWorld);
    }

    private static String upgradeType(String upgrade) {
        String lower = upgrade.toLowerCase(Locale.ROOT);
        if (lower.contains("sword")) return "swords";
        if (lower.contains("armor") || lower.contains("armour")) return "armor";
        if (lower.contains("forge")) return "forge";
        if (lower.contains("heal pool")) return "heal";
        return TIER_SUFFIX.matcher(lower).replaceFirst("");
    }

    private Path file() { return PulseClient.config().root().resolve(fileName); }

    private void load() {
        JsonObject json = JsonFiles.read(file());
        if (json == null) return;
        for (Entry<String, MinigameStats> entry : lifecycle.allTotals().entrySet()) {
            if (json.has(entry.getKey())) {
                lifecycle.allTotals().put(entry.getKey(), MinigameStats.fromJson(json.getAsJsonObject(entry.getKey())));
            }
        }
        if (json.has("DUEL_MODES")) {
            JsonObject duelJson = json.getAsJsonObject("DUEL_MODES");
            for (Entry<String, JsonElement> entry : duelJson.entrySet()) {
                lifecycle.duelModes().put(entry.getKey(), MinigameStats.fromJson(entry.getValue().getAsJsonObject()));
            }
        }
    }

    private synchronized void save() {
        if (PulseClient.config() == null) return;
        JsonObject json = new JsonObject();
        for (Entry<String, MinigameStats> entry : lifecycle.allTotals().entrySet()) json.add(entry.getKey(), entry.getValue().toJson());
        JsonObject duelJson = new JsonObject();
        for (Entry<String, MinigameStats> entry : lifecycle.duelModes().entrySet()) duelJson.add(entry.getKey(), entry.getValue().toJson());
        json.add("DUEL_MODES", duelJson);
        JsonFiles.writeLater(file(), json);
    }
}

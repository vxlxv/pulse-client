package dev.pulse.client.modules.minigames;

import com.google.gson.JsonObject;

final class MinigameStats {
    int games;
    int wins;
    int losses;
    int kills;
    int deaths;
    int finalKills;
    int finalDeaths;
    int bedsBroken;
    int winstreak;
    int bestWinstreak;

    void win() {
        wins++;
        games++;
        winstreak++;
        bestWinstreak = Math.max(bestWinstreak, winstreak);
    }

    void loss() {
        losses++;
        games++;
        winstreak = 0;
    }

    double kd() { return deaths == 0 ? kills : (double) kills / deaths; }
    double fkdr() { return finalDeaths == 0 ? finalKills : (double) finalKills / finalDeaths; }
    double wl() { return losses == 0 ? wins : (double) wins / losses; }

    void reset() {
        games = wins = losses = kills = deaths = finalKills = finalDeaths = bedsBroken = winstreak = bestWinstreak = 0;
    }

    JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("games", games);
        json.addProperty("wins", wins);
        json.addProperty("losses", losses);
        json.addProperty("kills", kills);
        json.addProperty("deaths", deaths);
        json.addProperty("finalKills", finalKills);
        json.addProperty("finalDeaths", finalDeaths);
        json.addProperty("bedsBroken", bedsBroken);
        json.addProperty("winstreak", winstreak);
        json.addProperty("bestWinstreak", bestWinstreak);
        return json;
    }

    static MinigameStats fromJson(JsonObject json) {
        MinigameStats stats = new MinigameStats();
        stats.games = get(json, "games");
        stats.wins = get(json, "wins");
        stats.losses = get(json, "losses");
        stats.kills = get(json, "kills");
        stats.deaths = get(json, "deaths");
        stats.finalKills = get(json, "finalKills");
        stats.finalDeaths = get(json, "finalDeaths");
        stats.bedsBroken = get(json, "bedsBroken");
        stats.winstreak = get(json, "winstreak");
        stats.bestWinstreak = get(json, "bestWinstreak");
        return stats;
    }

    private static int get(JsonObject json, String key) {
        return json != null && json.has(key) && json.get(key).isJsonPrimitive() ? json.get(key).getAsInt() : 0;
    }
}

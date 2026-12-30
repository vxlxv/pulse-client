package dev.pulse.client.modules.minigames;

final class BedWarsStats extends MinigameStatsHud {
    BedWarsStats(GameTracker tracker) {
        super(tracker, "bedwars_stats", "BedWars Stats", "BEDWARS", "Counted from the games you play with Pulse",
                "trophy", 152.5, 100);
    }
}

package dev.pulse.client.service;

import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;

import java.util.Comparator;
import java.util.List;

/** The lines of a scoreboard as the game shows them. */
public final class Sidebar {
    private static final int MAX_LINES = 15;
    private static final Comparator<PlayerScoreEntry> ORDER = Comparator.comparing(PlayerScoreEntry::value).reversed()
            .thenComparing(PlayerScoreEntry::owner, String.CASE_INSENSITIVE_ORDER);

    private Sidebar() { }

    /** From top to bottom. */
    public static List<PlayerScoreEntry> entries(Objective objective) {
        return objective.getScoreboard().listPlayerScores(objective).stream().filter(entry -> !entry.isHidden()).sorted(ORDER).limit(MAX_LINES).toList();
    }

    public static Component name(Objective objective, PlayerScoreEntry entry) {
        return PlayerTeam.formatNameForTeam(objective.getScoreboard().getPlayersTeam(entry.owner()), entry.ownerName());
    }
}

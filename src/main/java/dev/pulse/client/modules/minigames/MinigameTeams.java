package dev.pulse.client.modules.minigames;

import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.EnumChatFormatting;

import java.util.Locale;

final class MinigameTeams {
    private MinigameTeams() { }

    static int color(String team) {
        String lower = team.toLowerCase(Locale.ROOT);
        if (lower.contains("red")) return 0xFFFF5555;
        if (lower.contains("blue")) return 0xFF5555FF;
        if (lower.contains("green")) return 0xFF55FF55;
        if (lower.contains("yellow")) return 0xFFFFFF55;
        if (lower.contains("pink")) return 0xFFFF55FF;
        if (lower.contains("aqua")) return 0xFF55FFFF;
        if (lower.contains("gray") || lower.contains("grey")) return 0xFFAAAAAA;
        if (lower.contains("white")) return 0xFFFFFFFF;
        return 0xFFFFFFFF;
    }

    static int colorPrefix(String prefix) {
        int colorIndex = -1;
        for (EnumChatFormatting formatting : EnumChatFormatting.values()) {
            if (formatting.isColor() && prefix.startsWith(formatting.toString())) {
                colorIndex = formatting.getColorIndex();
                break;
            }
        }
        switch (colorIndex) {
            case 12: return 0xFFFF5555;
            case 9: return 0xFF5555FF;
            case 10: return 0xFF55FF55;
            case 14: return 0xFFFFFF55;
            case 13: return 0xFFFF55FF;
            case 11: return 0xFF55FFFF;
            case 7: return 0xFFAAAAAA;
            case 8: return 0xFF555555;
            default: return 0xFFFFFFFF;
        }
    }
}

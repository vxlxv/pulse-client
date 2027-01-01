package dev.pulse.client.modules.extra;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.BooleanSetting;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class GameInformation extends TextHudModule {
    private final BooleanSetting mode = add(new BooleanSetting("gameMode", "Game mode", "Show your game mode", true));
    private final BooleanSetting difficulty = add(new BooleanSetting("difficulty", "Difficulty", "Show the world difficulty", true));
    private final BooleanSetting hardcore = add(new BooleanSetting("hardcore", "Hardcore", "Show whether the world is hardcore", true));

    public GameInformation() {
        super("game_info", "Game Information", "Your game mode, difficulty and hardcore state", Category.HUD, "gamepad-2");
    }

    @Override protected List<Line> lines(boolean preview) {
        List<Line> lines = new ArrayList<>(3);
        if (mode.on()) {
            String value = preview ? "Survival" : mc.player == null || mc.player.gameMode() == null ? "Unknown" : mc.player.gameMode().getShortDisplayName().getString();
            lines.add(new Line("MODE", value));
        }
        if (difficulty.on()) {
            String value = preview ? "Normal" : mc.level == null ? "Unknown" : mc.level.getDifficulty().getDisplayName().getString();
            lines.add(new Line("DIFFICULTY", value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1)));
        }
        if (hardcore.on()) {
            String value = preview ? "No" : mc.level == null ? "Unknown"
                    : mc.level.getLevelData().isHardcore() ? "Yes" : "No";
            lines.add(new Line("HARDCORE", value));
        }
        return lines;
    }
}

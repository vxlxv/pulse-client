package dev.pulse.client.modules.extra;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.world.EnumDifficulty;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class GameInformation extends TextHudModule {
    private final BooleanSetting mode = add(new BooleanSetting("gameMode", "Game mode", "Show the own game mode", true));
    private final BooleanSetting difficulty = add(new BooleanSetting("difficulty", "Difficulty", "Show the world difficulty", true));

    public GameInformation() {
        super("game_info", "Game Information", "Your game mode and world difficulty", Category.HUD, "gamepad-2");
    }

    @Override protected List<Line> lines(boolean preview) {
        List<Line> lines = new ArrayList<>(2);
        if (mode.on()) {
            String value = preview ? "Survival" : mc.playerController == null ? "Unknown"
                    : mc.playerController.getCurrentGameType().getName();
            value = value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1);
            lines.add(new Line("Mode", value));
        }
        if (difficulty.on()) {
            String value = preview ? "Normal" : mc.theWorld == null ? "Unknown"
                    : difficultyName(mc.theWorld.getDifficulty());
            lines.add(new Line("Difficulty", value));
        }
        return lines;
    }

    private static String difficultyName(EnumDifficulty value) {
        String name = value.name().toLowerCase(Locale.ROOT);
        return name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
    }
}

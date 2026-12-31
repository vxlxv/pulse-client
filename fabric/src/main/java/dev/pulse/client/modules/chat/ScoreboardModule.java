package dev.pulse.client.modules.chat;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.hud.HudRenderer;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.FormattedText;
import dev.pulse.client.render.Gfx;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.service.Sidebar;
import dev.pulse.client.service.Texts;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.util.ArrayList;
import java.util.List;

/** Replaces the vanilla sidebar with a HUD element, so it can be moved and scaled in the HUD editor. */
public final class ScoreboardModule extends HudModule {
    private static final float ROW = 10;
    private static ScoreboardModule instance;

    private final BooleanSetting hide = add(new BooleanSetting("hide", "Hide completely", "Do not show the scoreboard at all", false));
    private final BooleanSetting numbers = add(new BooleanSetting("numbers", "Score numbers", "The red numbers on the right", false));
    private final BooleanSetting accent = add(new BooleanSetting("accent", "Accent line", "Pulse gradient below the title", true));

    private static final class Board {
        String title;
        final List<String> names = new ArrayList<>();
        final List<String> scores = new ArrayList<>();
        float width;
    }

    private Board cached;
    private long cachedFrame = -1;

    public ScoreboardModule() {
        super("scoreboard_style", "Scoreboard Styling", "Restyle, move, scale or hide the sidebar scoreboard", Category.HUD, "list-ordered", 2, 1, -2, 0);
        instance = this;
    }

    public static boolean replacesVanilla() { return instance != null && instance.isEnabled(); }

    /** Same choice as vanilla: the sidebar of the player's team colour wins over the general one. */
    private static Objective objective() {
        if (mc.level == null || mc.player == null) return null;
        Scoreboard scoreboard = mc.level.getScoreboard();
        PlayerTeam team = scoreboard.getPlayersTeam(mc.player.getScoreboardName());
        Objective objective = null;
        DisplaySlot slot = team == null ? null : DisplaySlot.teamColorToSlot(team.getColor());
        if (slot != null) objective = scoreboard.getDisplayObjective(slot);
        return objective != null ? objective : scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
    }

    private Board board(boolean preview) {
        if (cachedFrame == HudRenderer.frame() && cached != null) return cached;
        cachedFrame = HudRenderer.frame();
        cached = new Board();
        Objective objective = objective();
        if (objective == null) {
            cached.title = "\u00a7lSCOREBOARD";
            for (int i = 3; i > 0; i--) {
                cached.names.add("\u00a77Example line \u00a7f" + i);
                cached.scores.add(String.valueOf(i));
            }
        } else {
            cached.title = Privacy.get().text(Texts.formatted(objective.getDisplayName()));
            NumberFormat format = objective.numberFormatOrDefault(StyledFormat.SIDEBAR_DEFAULT);
            for (PlayerScoreEntry entry : Sidebar.entries(objective)) {
                cached.names.add(Privacy.get().text(Texts.formatted(Sidebar.name(objective, entry))));
                cached.scores.add(Texts.plain(entry.formatValue(format)));
            }
        }
        cached.width = measure(cached.title);
        for (int i = 0; i < cached.names.size(); i++) {
            cached.width = Math.max(cached.width, measure(cached.names.get(i)) + (numbers.on() ? 10 + measure(cached.scores.get(i)) : 0));
        }
        return cached;
    }

    private float measure(String text) { return font.is("Minecraft") ? mc.font.width(text) : FormattedText.width(text, TEXT_SIZE); }

    private void write(String text, float x, float y, int color) {
        if (font.is("Minecraft")) Gfx.string(text, x, y + 1, color);
        else FormattedText.draw(text, x, y, TEXT_SIZE, color);
    }

    @Override public boolean hasContent() { return !hide.on() && objective() != null; }
    @Override public float width(boolean preview) { return board(preview).width + 12; }
    @Override public float height(boolean preview) { return board(preview).names.size() * ROW + 20; }

    @Override protected void draw(float partialTicks, boolean preview) {
        Board board = board(preview);
        float right = board.width + 6;
        write(board.title, 6 + (board.width - measure(board.title)) / 2, 3, textColor.argb());
        if (accent.on()) Render2D.horizontalGradient(6, 14.5f, board.width, 0.8f, 0.4f, Theme.primary(), Theme.secondary());
        for (int i = 0; i < board.names.size(); i++) {
            float y = 17 + i * ROW;
            write(board.names.get(i), 6, y, textColor.argb());
            if (numbers.on()) write(board.scores.get(i), right - measure(board.scores.get(i)), y, Colors.withAlpha(Theme.DANGER, 0xFF));
        }
    }
}

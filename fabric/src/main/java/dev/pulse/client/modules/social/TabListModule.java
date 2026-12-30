package dev.pulse.client.modules.social;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Gfx;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

/** Changes applied by PlayerTabOverlayMixin. */
public final class TabListModule extends Module {
    private static final float PING_SCALE = 0.65f;
    private static TabListModule instance;

    private final BooleanSetting numericPing = add(new BooleanSetting("numericPing", "Ping in numbers", "Show milliseconds instead of bars", true));
    private final BooleanSetting friends = add(new BooleanSetting("friends", "Highlight friends", "Mark friends with a star", true));
    private final BooleanSetting count = add(new BooleanSetting("count", "Player count", "Show how many players are listed", true));
    private final NumberSetting rows = add(new NumberSetting("rows", "Rows per column", "", 20, 10, 40, 1));
    private final NumberSetting limit = add(new NumberSetting("limit", "Maximum players", "Vanilla stops at 80", 80, 20, 200, 10));

    public TabListModule() {
        super("tab_list", "Tab List Enhancements", "Numeric ping, highlighted friends and more players in the tab list", Category.SOCIAL, "table-2");
        instance = this;
    }

    @Override public String[] keywords() { return new String[] {"players", "ping"}; }

    private static TabListModule active() { return instance != null && instance.isEnabled() ? instance : null; }

    public static int rows() { return active() == null ? 20 : instance.rows.asInt(); }
    public static int limit() { return active() == null ? 80 : instance.limit.asInt(); }

    public static Component decorate(Component shown, String name) {
        return active() != null && instance.friends.on() && name != null && SocialModules.friends().contains(name) ? Component.literal("\u2605 ").withStyle(ChatFormatting.AQUA).append(Component.empty().withStyle(ChatFormatting.WHITE).append(shown)) : shown;
    }

    /** Draws the ping right-aligned in the space vanilla reserves for the bars. Returns false to let vanilla draw. */
    public static boolean drawPing(int right, int y, int ping) {
        if (active() == null || !instance.numericPing.on()) return false;
        int color = ping <= 0 ? Theme.TEXT_FAINT : ping < 80 ? Theme.SUCCESS : ping < 180 ? Theme.WARNING : Theme.DANGER;
        Font font = Minecraft.getInstance().font;
        String text = ping <= 0 ? "?" : String.valueOf(Math.min(ping, 9999));
        Gfx.push();
        Gfx.translate(right - 1, y + 1.5f);
        Gfx.scale(PING_SCALE, PING_SCALE);
        Gfx.string(text, -font.width(text), 0, color);
        Gfx.pop();
        return true;
    }

    public static void drawCount(int screenWidth) {
        if (active() == null || !instance.count.on()) return;
        Minecraft mc = Minecraft.getInstance();
        int players = mc.player.connection.getOnlinePlayers().size();
        String text = players + (players == 1 ? " player" : " players");
        Gfx.string(text, (screenWidth - mc.font.width(text)) / 2f, 0, Colors.withAlpha(Theme.TEXT_MUTED, 0xFF));
    }
}

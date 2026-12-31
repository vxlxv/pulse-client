package dev.pulse.client.ui.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.PulseScreen;
import dev.pulse.client.ui.Ui;
import net.minecraft.client.gui.GuiLanguage;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraftforge.fml.client.GuiModList;

public final class MainMenuScreen extends PulseScreen {
    private final long opened = System.currentTimeMillis();

    public MainMenuScreen() { super(null); }

    @Override protected void draw(float w, float h, float partialTicks) {
        float age = (System.currentTimeMillis() - opened) / 1000f;
        float intro = PulseClient.settings().animations.on() ? 1 - (float) Math.pow(1 - Math.min(1, age / 0.6f), 3) : 1;
        Render2D.backdrop(w, h, System.currentTimeMillis() % 1_000_000 / 1000f);

        float cx = w / 2;
        float top = h / 2 - 128 + (1 - intro) * 10;
        Render2D.logo(cx - 21, top, 42);
        float titleWidth = Fonts.BOLD.width("PULSE", 30);
        Fonts.BOLD.draw("PULSE", cx - titleWidth / 2, top + 50, 30, Colors.alpha(Theme.TEXT, intro));
        Fonts.MEDIUM.drawCentered("CLIENT  \u00b7  1.8.9", cx, top + 86, 8, Colors.alpha(Theme.TEXT_MUTED, intro));
        Render2D.pulseLine(cx - 90, top + 108, 180, 9, 1, Colors.alpha(Theme.primary(), 0.9), Colors.alpha(Theme.secondary(), 0.9), Math.min(1, age / 1.1f));

        float bw = 200;
        float bx = cx - bw / 2;
        float y = top + 126;
        if (ui.button("single", "Singleplayer", "play", bx, y, bw, 26, Ui.Style.PRIMARY)) mc.displayGuiScreen(new GuiSelectWorld(this));
        y += 32;
        if (ui.button("multi", "Multiplayer", "server", bx, y, bw, 26, Ui.Style.SECONDARY)) mc.displayGuiScreen(new GuiMultiplayer(this));
        y += 32;
        float half = (bw - 6) / 2;
        if (ui.button("mods", "Pulse Mods", "puzzle", bx, y, half, 24, Ui.Style.SECONDARY)) mc.displayGuiScreen(new PulseMenuScreen(this));
        if (ui.button("options", "Settings", "settings", bx + half + 6, y, half, 24, Ui.Style.SECONDARY)) mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings));

        String name = Privacy.get().playerName(mc.getSession().getUsername());
        float nameW = Fonts.MEDIUM.width(name, 8);
        Render2D.rounded(12, 12, nameW + 32, 22, 11, 0x66181822);
        Render2D.circle(23, 23, 7, Theme.primary());
        Fonts.icon("user", 19, 19, 8, 0xFFFFFFFF);
        Fonts.MEDIUM.draw(name, 35, 18, 8, Theme.TEXT);

        float ix = w - 12;
        ix -= 20;
        if (ui.iconButton("quit", "log-out", "Quit game", ix, 12, 20, Theme.TEXT_MUTED)) mc.shutdown();
        ix -= 24;
        if (ui.iconButton("lang", "globe", "Language", ix, 12, 20, Theme.TEXT_MUTED)) mc.displayGuiScreen(new GuiLanguage(this, mc.gameSettings, mc.getLanguageManager()));
        ix -= 24;
        if (ui.iconButton("forge", "box", "Installed Forge mods", ix, 12, 20, Theme.TEXT_MUTED)) mc.displayGuiScreen(new GuiModList(this));
        for (MenuPage page : PulseClient.pages()) {
            if (!page.isAvailable()) continue;
            ix -= 24;
            if (ui.iconButton("page:" + page.title(), page.icon(), page.title(), ix, 12, 20, Theme.TEXT_MUTED)) mc.displayGuiScreen(new PulseMenuScreen(this, page));
        }

        Fonts.REGULAR.draw("Pulse Client " + PulseClient.version(), 12, h - 20, 7, Theme.TEXT_FAINT);
        Fonts.REGULAR.drawRight("Not affiliated with Mojang or Microsoft", w - 12, h - 20, 7, Theme.TEXT_FAINT);
    }

    /** Escape has nowhere to go from the title screen. */
    @Override protected void close() { }
}

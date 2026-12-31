package dev.pulse.client.ui.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.SampleItems;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.PulseScreen;
import net.minecraft.client.gui.screens.Screen;

import java.util.ArrayList;
import java.util.List;

/** The Pulse menu: a sidebar of pages and the current page. */
public final class PulseMenuScreen extends PulseScreen {
    private static final float SIDEBAR = 112;

    private final List<MenuPage> pages = new ArrayList<>();
    private MenuPage current;

    public PulseMenuScreen(Screen parent) { this(parent, null); }

    public PulseMenuScreen(Screen parent, MenuPage start) {
        super(parent);
        SampleItems.prepare();
        pages.add(new ModsPage());
        for (MenuPage page : PulseClient.pages()) if (page.isAvailable()) pages.add(page);
        pages.add(new SettingsPage());
        current = start == null ? pages.get(0) : start;
        current.onOpen();
    }

    /** Shows the page with the given title, if there is one. */
    public void show(String title) {
        for (MenuPage page : pages) {
            if (page.title().equals(title)) open(page);
        }
    }

    private void open(MenuPage page) {
        if (page == current) return;
        ui.closePopup();
        current.onClose();
        current = page;
        ui.setAnimation("page", 0);
        current.onOpen();
    }

    @Override public void removed() {
        super.removed();
        current.onClose();
    }

    @Override protected void draw(float w, float h, float partialTicks) {
        if (mc.level == null) Render2D.backdrop(w, h, System.currentTimeMillis() % 1_000_000 / 1000f);
        else Render2D.rect(0, 0, w, h, 0x99060609);

        float pw = Math.min(w - 40, 640);
        float ph = Math.min(h - 32, 372);
        float x = (w - pw) / 2;
        float y = (h - ph) / 2;
        Render2D.shadow(x, y, pw, ph, 12, 22, 0xB0000000);
        Render2D.rounded(x, y, pw, ph, 12, 0xFA0F0F15);
        Render2D.outline(x, y, pw, ph, 12, 0.7f, Theme.BORDER);

        Render2D.logo(x + 14, y + 14, 20);
        Fonts.BOLD.draw("PULSE", x + 41, y + 13, 11, Theme.TEXT);
        Fonts.REGULAR.draw("Client " + PulseClient.version(), x + 41, y + 27, 6.5f, Theme.TEXT_FAINT);

        float ny = y + 52;
        // Every page has to fit above the two entries at the bottom.
        float step = Math.min(24, (ph - 112) / pages.size());
        for (MenuPage page : pages) {
            nav(page.title(), page.icon(), page == current, x + 8, ny, Math.min(21, step - 1), () -> open(page));
            ny += step;
        }
        nav("HUD Editor", "move", false, x + 8, y + ph - 58, 21, () -> mc.setScreen(new HudEditorScreen(this)));
        nav(parent == null ? "Back to game" : "Back", "chevron-left", false, x + 8, y + ph - 34, 21, this::close);
        Render2D.rect(x + SIDEBAR, y + 12, 0.6f, ph - 24, Theme.BORDER);

        float slide = 1 - ui.animate("page", 1, 14);
        float cx = x + SIDEBAR + 14;
        float cw = pw - SIDEBAR - 28;
        ui.clip(cx - 4, y + 1, cw + 8, ph - 2);
        current.draw(ui, cx, y + 14 + slide * 8, cw, ph - 28);
        ui.endClip();
    }

    private void nav(String title, String icon, boolean selected, float x, float y, float h, Runnable action) {
        float w = SIDEBAR - 16;
        boolean hover = ui.hovered(x, y, w, h);
        float t = ui.animate("nav:" + title, selected ? 1 : hover ? 0.35f : 0, 14);
        Render2D.horizontalGradient(x, y, w, h, 6, Colors.alpha(Theme.primary(), 0.32 * t), Colors.alpha(Theme.secondary(), 0.10 * t));
        if (selected) Render2D.verticalGradient(x, y + 5, 2, h - 10, 1, Theme.primary(), Theme.secondary());
        int color = Colors.mix(Theme.TEXT_MUTED, Theme.TEXT, t * 1.5);
        Fonts.icon(icon, x + 8, y + h / 2 - 4.5f, 9, color);
        Fonts.MEDIUM.draw(title, x + 23, y + h / 2 - 5.5f, 8, color);
        if (hover && ui.isPressed()) action.run();
    }
}

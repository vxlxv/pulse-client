package dev.pulse.client.ui.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.config.ConfigManager;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.Setting;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.Ui;

import java.util.ArrayList;
import java.util.List;

/** Module browser with search, category filters and an inline settings panel. */
final class ModsPage implements MenuPage {
    private static final String ALL = "All";
    private static final String FAVORITES = "Favorites";
    private static final String RECENT = "Recent";

    private String query = "";
    private String filter = ALL;
    private Module selected;

    @Override public String title() { return "Mods"; }
    @Override public String icon() { return "puzzle"; }

    @Override public void draw(Ui ui, float x, float y, float w, float h) {
        Fonts.BOLD.draw("Mods", x, y, 13, Theme.TEXT);
        String typed = ui.textField("mods.search", query, "Search mods\u2026", "search", 40, x + w - 150, y - 1, 150, 19);
        if (!typed.equals(query)) {
            query = typed;
            ui.resetScroll("mods");
        }
        float chipsH = chips(ui, x, y + 27, w);
        float top = y + 27 + chipsH + 6;
        float panel = ui.animate("mods.panel", selected == null ? 0 : 1, 14);
        float panelW = 214 * panel;
        grid(ui, visible(), x, top, w - panelW, y + h - top);
        if (selected != null && panel > 0.6f) settings(ui, selected, x + w - 206, top, 206, y + h - top);
    }

    private float chips(Ui ui, float x, float y, float w) {
        List<String> names = new ArrayList<>();
        names.add(ALL);
        names.add(FAVORITES);
        names.add(RECENT);
        for (Category category : Category.values()) {
            if (!PulseClient.modules().search("", category).isEmpty()) names.add(category.title);
        }
        float cx = x;
        float cy = y;
        for (String name : names) {
            float cw = Fonts.MEDIUM.width(name, 7.5f) + 14;
            if (cx + cw > x + w) {
                cx = x;
                cy += 19;
            }
            boolean on = name.equals(filter);
            boolean hover = ui.hovered(cx, cy, cw, 16);
            float t = ui.animate("chip:" + name, on ? 1 : 0, 16);
            Render2D.rounded(cx, cy, cw, 16, 8, hover ? Theme.SURFACE_HOVER : Theme.SURFACE);
            if (t > 0) Render2D.horizontalGradient(cx, cy, cw, 16, 8, Colors.alpha(Theme.button(Theme.primaryShade(0xFF7A48F5)), t), Colors.alpha(Theme.button(Theme.secondaryShade(0xFF16B5CF)), t));
            Fonts.MEDIUM.draw(name, cx + 7, cy + 3.5f, 7.5f, Colors.mix(Theme.TEXT_MUTED, Theme.TEXT, t));
            if (hover && ui.isPressed()) {
                filter = name;
                ui.resetScroll("mods");
            }
            cx += cw + 5;
        }
        return cy - y + 16;
    }

    private List<Module> visible() {
        ConfigManager config = PulseClient.config();
        Category category = null;
        for (Category candidate : Category.values()) {
            if (candidate.title.equals(filter)) category = candidate;
        }
        List<Module> found = PulseClient.modules().search(query, category);
        if (filter.equals(FAVORITES)) found.removeIf(m -> !config.isFavorite(m));
        if (filter.equals(RECENT)) {
            List<String> recent = config.recentModules();
            found.removeIf(m -> !recent.contains(m.id()));
            found.sort(java.util.Comparator.comparingInt(m -> recent.indexOf(m.id())));
        }
        return found;
    }

    private void grid(Ui ui, List<Module> modules, float x, float y, float w, float h) {
        int columns = Math.max(1, (int) ((w + 2) / 150));
        float gap = 7;
        float cardW = (w - 6 - gap * (columns - 1)) / columns;
        float cardH = 52;
        float cy = ui.beginScroll("mods", x - 1, y, w + 1, h);
        if (modules.isEmpty()) {
            Fonts.MEDIUM.drawCentered(filter.equals(FAVORITES) ? "Star a mod to keep it here" : "No mods found", x + w / 2, y + h / 2 - 10, 9, Theme.TEXT_FAINT);
        }
        for (int i = 0; i < modules.size(); i++) {
            float mx = x + i % columns * (cardW + gap);
            float my = cy + 1 + i / columns * (cardH + gap);
            if (my + cardH >= y && my <= y + h) card(ui, modules.get(i), mx, my, cardW, cardH);
        }
        int rows = (modules.size() + columns - 1) / columns;
        ui.endScroll("mods", x - 1, y, w + 1, h, rows * (cardH + gap) + 2);
    }

    private void card(Ui ui, Module module, float x, float y, float w, float h) {
        String id = module.id();
        boolean hover = ui.hovered(x, y, w, h);
        float on = ui.animate("on:" + id, module.isEnabled() ? 1 : 0, 14);
        float t = ui.animate("card:" + id, hover || module == selected ? 1 : 0, 14);
        Render2D.rounded(x, y, w, h, 8, Colors.mix(0xFF15151D, 0xFF1D1D27, t));
        Render2D.outlineGradient(x, y, w, h, 8, 0.7f, Colors.mix(Theme.BORDER, Colors.withAlpha(Theme.primary(), 0xC0), on), Colors.mix(Theme.BORDER, Colors.withAlpha(Theme.secondary(), 0xC0), on));
        Render2D.rounded(x + 8, y + 8, 18, 18, 5, Colors.mix(0xFF23232F, Theme.primaryShade(0xFF3A2A6E), on));
        Fonts.icon(module.icon(), x + 12, y + 12, 10, Colors.mix(Theme.TEXT_MUTED, Theme.primaryShade(0xFFCFC0FF), on));
        Fonts.BOLD.draw(Fonts.BOLD.trim(module.name(), 8, w - 64), x + 32, y + 8, 8, Theme.TEXT);
        Fonts.REGULAR.draw(module.category().title, x + 32, y + 18, 6.5f, Theme.TEXT_FAINT);
        Fonts.REGULAR.draw(Fonts.REGULAR.trim(module.description(), 7, w - 44), x + 8, y + 35, 7, Theme.TEXT_MUTED);
        if (hover) ui.tooltip(module.description());

        boolean favorite = PulseClient.config().isFavorite(module);
        boolean starred = (hover || favorite) && ui.iconButton("fav:" + id, "star", favorite ? "Remove from favorites" : "Add to favorites",
                x + w - 20, y + 33, 14, favorite ? Theme.WARNING : Theme.TEXT_FAINT);
        boolean toggled = ui.toggle("mod:" + id, module.isEnabled(), x + w - 29, y + 9);
        if (starred) PulseClient.config().toggleFavorite(module);
        else if (toggled) {
            module.toggle();
            PulseClient.config().touchRecent(module);
        } else if (hover && ui.isPressed()) {
            selected = module == selected ? null : module;
            ui.resetScroll("mod.settings");
            if (selected != null) PulseClient.config().touchRecent(module);
        }
    }

    private void settings(Ui ui, Module module, float x, float y, float w, float h) {
        Render2D.rounded(x, y, w, h, 8, 0xFF15151D);
        Render2D.outline(x, y, w, h, 8, 0.7f, Theme.BORDER);
        Fonts.icon(module.icon(), x + 10, y + 11, 10, Theme.primary());
        Fonts.BOLD.draw(Fonts.BOLD.trim(module.name(), 9, w - 74), x + 25, y + 9, 9, Theme.TEXT);
        if (ui.iconButton("mod.reset", "rotate-ccw", "Reset to defaults", x + w - 38, y + 8, 14, Theme.TEXT_MUTED)) module.resetToDefaults();
        if (ui.iconButton("mod.close", "x", "Close", x + w - 21, y + 8, 14, Theme.TEXT_MUTED)) selected = null;
        float dy = y + 27;
        for (String line : Ui.wrap(module.description(), 7, w - 20)) {
            Fonts.REGULAR.draw(line, x + 10, dy, 7, Theme.TEXT_MUTED);
            dy += 9.5f;
        }
        dy += 5;
        Render2D.rect(x + 10, dy, w - 20, 0.6f, Theme.BORDER);
        dy += 3;
        float listH = y + h - dy - 5;
        float start = ui.beginScroll("mod.settings", x + 4, dy, w - 6, listH);
        float sy = start;
        for (Setting<?> setting : module.settings()) {
            if (setting.isVisible()) sy += ui.setting(module.id(), setting, x + 10, sy, w - 24);
        }
        ui.endScroll("mod.settings", x + 4, dy, w - 6, listH, sy - start + 4);
    }
}

package dev.pulse.client.ui.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.config.AccentSettings;
import dev.pulse.client.config.ConfigManager;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.Setting;
import dev.pulse.client.setting.SettingGroup;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.Ui;

import java.awt.Desktop;
import java.io.IOException;

/** Client-wide options, all keybinds, and configuration profiles. */
final class SettingsPage implements MenuPage {
    private static final String[] TABS = {"General", "Interface", "HUD", "Performance", "Privacy", "Integrations", "Keybinds", "Profiles"};

    private String tab = TABS[0];
    private String newProfile = "";
    private String confirmDelete;
    private boolean confirmReset;

    @Override public String title() { return "Settings"; }
    @Override public String icon() { return "settings"; }

    @Override public void draw(Ui ui, float x, float y, float w, float h) {
        Fonts.BOLD.draw("Settings", x, y, 13, Theme.TEXT);
        float tx = x;
        float ty = y + 26;
        for (String name : TABS) {
            float tw = Fonts.MEDIUM.width(name, 7.5f) + 13;
            boolean hover = ui.hovered(tx, ty, tw, 18);
            float t = ui.animate("tab:" + name, name.equals(tab) ? 1 : 0, 16);
            Fonts.MEDIUM.draw(name, tx + 6, ty + 3, 7.5f, Colors.mix(hover ? Theme.TEXT : Theme.TEXT_MUTED, Theme.TEXT, t));
            Render2D.horizontalGradient(tx + 6, ty + 16, (tw - 12) * t, 1.4f, 0.7f, Theme.primary(), Theme.secondary());
            if (hover && ui.isPressed()) {
                tab = name;
                ui.resetScroll("settings");
            }
            tx += tw;
        }
        Render2D.rect(x, ty + 18, w, 0.6f, Theme.BORDER);
        float top = ty + 25;
        float height = y + h - top;
        float start = ui.beginScroll("settings", x, top, w, height);
        float end = content(ui, x, start, w - 8);
        ui.endScroll("settings", x, top, w, height, end - start + 4);
    }

    private float content(Ui ui, float x, float y, float w) {
        switch (tab) {
            case "General": return group(ui, PulseClient.settings().general, x, y, w);
            case "Interface": return group(ui, PulseClient.settings().ui, x, y, w);
            case "Performance": return modules(ui, Category.PERFORMANCE, x, group(ui, PulseClient.settings().performance, x, y, w), w);
            case "HUD": return modules(ui, Category.HUD, x, y, w);
            case "Integrations": return modules(ui, Category.INTEGRATIONS, x, y, w);
            case "Privacy": return privacy(ui, x, y, w);
            case "Keybinds": return keybinds(ui, x, y, w);
            default: return profiles(ui, x, y, w);
        }
    }

    private float group(Ui ui, SettingGroup group, float x, float y, float w) {
        Fonts.REGULAR.draw(group.description(), x, y, 7.5f, Theme.TEXT_FAINT);
        y += 14;
        for (Setting<?> setting : group.settings()) {
            if (setting == PulseClient.settings().accent.palette) y += accent(ui, x, y, w);
            else if (setting.isVisible()) y += ui.setting("client." + group.id(), setting, x, y, w);
        }
        return y;
    }

    /** The colour pairs to choose from, each shown as it will look. Returns the height. */
    private float accent(Ui ui, float x, float y, float w) {
        AccentSettings accent = PulseClient.settings().accent;
        Fonts.MEDIUM.draw(accent.palette.name(), x, y + 3, 8, Theme.TEXT);
        Fonts.REGULAR.draw(Fonts.REGULAR.trim(accent.palette.description(), 7, w), x, y + 14, 7, Theme.TEXT_FAINT);
        int count = accent.palette.options().size();
        float gap = 5;
        float cell = (w - gap * (count - 1)) / count;
        for (int i = 0; i < count; i++) {
            String option = accent.palette.options().get(i);
            float cx = x + i * (cell + gap);
            float cy = y + 28;
            boolean chosen = accent.palette.is(option);
            boolean hover = ui.hovered(cx, cy, cell, 32);
            int[] colors = accent.colors(option);
            Render2D.horizontalGradient(cx, cy, cell, 18, 5, colors[0] | 0xFF000000, colors[1] | 0xFF000000);
            if (chosen || hover) Render2D.outline(cx - 1.5f, cy - 1.5f, cell + 3, 21, 6, 1, chosen ? Theme.TEXT : Theme.TEXT_FAINT);
            Fonts.REGULAR.drawCentered(Fonts.REGULAR.trim(option, 7, cell + 4), cx + cell / 2, cy + 22, 7, chosen ? Theme.TEXT : Theme.TEXT_MUTED);
            if (hover && ui.isPressed()) accent.palette.set(option);
        }
        return 66;
    }

    private float modules(Ui ui, Category category, float x, float y, float w) {
        for (Module module : PulseClient.modules().search("", category)) {
            Render2D.rounded(x, y, w, 24, 6, 0xFF15151D);
            Fonts.icon(module.icon(), x + 8, y + 7, 10, module.isEnabled() ? Theme.primary() : Theme.TEXT_FAINT);
            Fonts.MEDIUM.draw(module.name(), x + 25, y + 7, 8, Theme.TEXT);
            Fonts.REGULAR.drawRight(Fonts.REGULAR.trim(module.description(), 7, w - 170), x + w - 40, y + 7.5f, 7, Theme.TEXT_FAINT);
            if (ui.toggle("list:" + module.id(), module.isEnabled(), x + w - 30, y + 6)) module.toggle();
            y += 28;
        }
        return y;
    }

    private float privacy(Ui ui, float x, float y, float w) {
        Module stream = PulseClient.modules().get("stream_mode");
        if (stream == null) return y;
        Fonts.REGULAR.draw(stream.description(), x, y, 7.5f, Theme.TEXT_FAINT);
        y += 14;
        Fonts.BOLD.draw("Stream Mode", x, y + 7, 8, Theme.TEXT);
        if (ui.toggle("privacy.stream", stream.isEnabled(), x + w - 22, y + 6)) stream.toggle();
        y += 24;
        for (Setting<?> setting : stream.settings()) {
            if (setting.isVisible()) y += ui.setting("privacy", setting, x, y, w);
        }
        return y;
    }

    private float keybinds(Ui ui, float x, float y, float w) {
        y = group(ui, PulseClient.settings().keys, x, y, w) + 4;
        Render2D.rect(x, y, w, 0.6f, Theme.BORDER);
        y += 4;
        for (Module module : PulseClient.modules().all()) {
            Fonts.icon(module.icon(), x, y + 7, 9, Theme.TEXT_FAINT);
            Fonts.MEDIUM.draw(module.name(), x + 15, y + 6, 8, Theme.TEXT);
            ui.keyButton("keys." + module.id(), module.bind(), x + w - 96, y + 2, 96, 18);
            y += 23;
        }
        return y;
    }

    private float profiles(Ui ui, float x, float y, float w) {
        ConfigManager config = PulseClient.config();
        Fonts.REGULAR.draw("Each profile stores every mod's state, settings, keybinds and HUD position.", x, y, 7.5f, Theme.TEXT_FAINT);
        y += 16;
        newProfile = ui.textField("profile.name", newProfile, "New profile name", "plus", 32, x, y, w - 86, 20);
        boolean create = ui.button("profile.create", "Create", null, x + w - 80, y, 80, 20, Ui.Style.PRIMARY);
        if ((create || ui.submitted("profile.name")) && !newProfile.isEmpty()) {
            if (config.createProfile(newProfile.trim())) newProfile = "";
            else PulseClient.notifications().error("Profile not created", "Use a new name with letters, digits, spaces, - or _");
        }
        y += 28;
        String server = PulseClient.session().server();
        for (String name : config.profiles()) {
            boolean active = name.equals(config.activeProfile());
            Render2D.rounded(x, y, w, 26, 6, 0xFF15151D);
            if (active) Render2D.outlineGradient(x, y, w, 26, 6, 0.7f, Theme.primary(), Theme.secondary());
            Fonts.MEDIUM.draw(name, x + 10, y + 7.5f, 8, Theme.TEXT);
            float bx = x + w - 6;
            if (!name.equals(ConfigManager.DEFAULT_PROFILE)) {
                boolean confirming = name.equals(confirmDelete);
                float bw = confirming ? 54 : 20;
                bx -= bw;
                if (ui.button("del:" + name, confirming ? "Delete?" : "", confirming ? null : "trash-2", bx, y + 4, bw, 18, Ui.Style.DANGER)) {
                    if (confirming) config.deleteProfile(name);
                    confirmDelete = confirming ? null : name;
                }
                bx -= 5;
            }
            if (server != null) {
                boolean bound = name.equals(config.profileForServer(server));
                bx -= 82;
                if (ui.button("srv:" + name, bound ? "Used here" : "Use on server", null, bx, y + 4, 82, 18, bound ? Ui.Style.PRIMARY : Ui.Style.SECONDARY)) {
                    config.bindServer(server, bound ? null : name);
                }
                bx -= 5;
            }
            if (!active) {
                bx -= 50;
                if (ui.button("use:" + name, "Use", null, bx, y + 4, 50, 18, Ui.Style.SECONDARY)) config.switchProfile(name);
            } else {
                Fonts.MEDIUM.drawRight("Active", bx - 4, y + 8, 7, Theme.secondary());
            }
            y += 30;
        }
        y += 4;
        if (ui.button("cfg.folder", "Open config folder", "folder", x, y, 126, 20, Ui.Style.SECONDARY)) openFolder(config);
        if (ui.button("cfg.reset", confirmReset ? "Really reset this profile?" : "Reset active profile", "rotate-ccw", x + 132, y, 160, 20, Ui.Style.DANGER)) {
            if (confirmReset) config.resetActiveProfile();
            confirmReset = !confirmReset;
        }
        return y + 24;
    }

    private static void openFolder(ConfigManager config) {
        dev.pulse.client.service.Tasks.io().execute(() -> {
            try {
                Desktop.getDesktop().open(config.root().toFile());
            } catch (IOException | RuntimeException e) {
                PulseClient.notifications().error("Could not open folder", String.valueOf(e.getMessage()));
            }
        });
    }
}

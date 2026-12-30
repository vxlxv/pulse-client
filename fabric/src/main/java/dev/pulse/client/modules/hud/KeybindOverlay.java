package dev.pulse.client.modules.hud;

import dev.pulse.client.PulseClient;
import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Keybinds;
import dev.pulse.client.setting.BooleanSetting;

import java.util.ArrayList;
import java.util.List;

public final class KeybindOverlay extends TextHudModule {
    private final BooleanSetting inactive = add(new BooleanSetting("inactive", "Show disabled mods", "Also list bound mods that are switched off", false));

    public KeybindOverlay() {
        super("keybind_overlay", "Keybind Overlay", "Lists your mod keybinds and which mods are on", Category.HUD, "list", 0, 0, 112, 30);
    }

    @Override protected List<Line> lines(boolean preview) {
        List<Line> lines = new ArrayList<>();
        for (Module module : PulseClient.modules().all()) {
            if (!module.bind().isBound() || !module.isEnabled() && !inactive.on()) continue;
            lines.add(new Line(Keybinds.displayName(module.bind().key()), module.name(), module.isEnabled() ? 0 : Theme.TEXT_FAINT));
        }
        if (lines.isEmpty() && preview) lines.add(new Line("C", "Zoom"));
        return lines;
    }
}

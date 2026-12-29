package dev.pulse.client.modules.core;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;

final class UiProfilesModule extends Module {
    UiProfilesModule() {
        super("ui_profiles", "UI Profiles", "Switches to the next saved HUD layout with its keybind; save layouts in the HUD editor", Category.HUD, "layers");
    }

    @Override public boolean enabledByDefault() { return true; }
    @Override public String[] keywords() { return new String[] {"layout"}; }

    @Override public void onBindPressed() {
        if (!isEnabled()) return;
        String name = PulseClient.layouts().next();
        PulseClient.notifications().info(icon(), "HUD layout", name == null ? "No layouts saved yet" : name);
    }
}

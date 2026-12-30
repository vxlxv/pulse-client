package dev.pulse.client.modules.core;

import dev.pulse.client.module.ModuleManager;

public final class CoreModules {
    private CoreModules() { }

    public static void register(ModuleManager modules) {
        modules.register(new HudEditorModule());
        modules.register(new UiProfilesModule());
    }
}

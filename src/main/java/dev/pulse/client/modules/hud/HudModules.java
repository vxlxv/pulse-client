package dev.pulse.client.modules.hud;

import dev.pulse.client.module.ModuleManager;

public final class HudModules {
    private HudModules() { }

    public static void register(ModuleManager modules) {
        modules.register(new FpsCounter());
        modules.register(new CpsCounter());
    }
}

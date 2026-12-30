package dev.pulse.client.modules.cosmetics;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.ModuleManager;

public final class CosmeticModules {
    private CosmeticModules() { }

    public static void register(ModuleManager modules) {
        Cape cape = new Cape();
        Bandana bandana = new Bandana();
        modules.register(cape);
        modules.register(bandana);
        PulseClient.pages().add(new CosmeticsPage(cape, bandana));
    }
}

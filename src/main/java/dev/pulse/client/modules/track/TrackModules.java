package dev.pulse.client.modules.track;

import dev.pulse.client.module.ModuleManager;

public final class TrackModules {
    private TrackModules() { }

    public static void register(ModuleManager modules) {
        modules.register(new PlayTime());
        modules.register(new DistanceTravelled());
        modules.register(new DeathCounter());
        modules.register(new CpsGraph());
        modules.register(new SpeedGraph());
        modules.register(new SpawnCompass());
        modules.register(new PortalCoordinates());
        modules.register(new EnchantmentDisplay());
        modules.register(new Countdown());
    }
}

package dev.pulse.client.modules.extra;

import dev.pulse.client.module.ModuleManager;

public final class ExtraModules {
    private ExtraModules() { }

    public static void register(ModuleManager modules) {
        modules.register(new Notes());
        modules.register(new SleepTimer());
        modules.register(new DaylightBar());
        modules.register(new HeightMeter());
        modules.register(new JumpCounter());
        modules.register(new HitAccuracy());
        modules.register(new HealthLog());
        modules.register(new AirTimer());
        modules.register(new GameInformation());
    }
}

package dev.pulse.client.modules.info;

import dev.pulse.client.module.ModuleManager;

public final class InfoModules {
    private InfoModules() { }

    public static void register(ModuleManager modules) {
        modules.register(new DayCounter());
        modules.register(new LightLevel());
        modules.register(new ChunkInfo());
        modules.register(new RotationDisplay());
        modules.register(new ServerAddress());
        modules.register(new PlayerCount());
        modules.register(new InventorySpace());
        modules.register(new HealthDisplay());
        modules.register(new ProtectionDisplay());
        modules.register(new XpInfo());
        modules.register(new RealTime());
        modules.register(new TargetBlock());
        modules.register(new FallDistance());
        modules.register(new MountInfo());
        modules.register(new WeatherInfo());
    }
}

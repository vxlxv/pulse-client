package dev.pulse.client.modules.hud;

import dev.pulse.client.module.ModuleManager;

public final class HudModules {
    private HudModules() { }

    public static void register(ModuleManager modules) {
        modules.register(new FpsCounter());
        modules.register(new CpsCounter());
        modules.register(new Keystrokes());
        modules.register(new PingDisplay());
        modules.register(new CoordinatesDisplay());
        modules.register(new DirectionDisplay());
        modules.register(new BiomeDisplay());
        modules.register(new ClockDisplay());
        modules.register(new ArmorHud());
        modules.register(new PotionHud());
        modules.register(new HeldItemDurability());
        modules.register(new Speedometer());
        modules.register(new FrametimeGraph());
        modules.register(new MemoryMonitor());
        modules.register(new EntityCounter());
        modules.register(new RenderInfo());
        modules.register(new SessionTimer());
        modules.register(new Stopwatch());
        modules.register(new KeybindOverlay());
        modules.register(new ItemUseIndicator());
        modules.register(new ItemCounter());
        modules.register(new EntityInfo());
        modules.register(new NetGraph());
        modules.register(new SaturationHud());
    }
}

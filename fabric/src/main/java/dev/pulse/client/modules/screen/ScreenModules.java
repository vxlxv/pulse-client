package dev.pulse.client.modules.screen;

import dev.pulse.client.module.ModuleManager;

public final class ScreenModules {
    private ScreenModules() { }

    public static void register(ModuleManager modules) {
        modules.register(new PaperDoll());
        modules.register(new InventoryHud());
        modules.register(new InventorySearch());
        modules.register(new FoodTooltip());
        modules.register(new ItemDetails());
        modules.register(new BlockCounter());
        modules.register(new ArmorAlert());
        modules.register(new HealthAlert());
        modules.register(new EffectAlert());
        modules.register(new PickupLog());
        modules.register(new MenuBackground());
        modules.register(new DisconnectConfirm());
        modules.register(new DropProtection());
        modules.register(new SoundFilter());
        modules.register(new VanillaHud());
        modules.register(new ServerTps());
        modules.register(new DurabilityNumbers());
        modules.register(new HungerAlert());
        modules.register(new BreakReminder());
        modules.register(new IdleSaver());
        modules.register(new InventoryFullAlert());
        modules.register(new LowStackAlert());
        modules.register(new NightAlert());
        modules.register(new AlarmClock());
        modules.register(new BackgroundMute());
        modules.register(new PingAlert());
    }
}

package dev.pulse.client.modules.minigames;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.ModuleManager;
import net.minecraftforge.common.MinecraftForge;

public final class MinigameModules {
    private MinigameModules() { }

    public static void register(ModuleManager modules) {
        GameTracker tracker = new GameTracker();
        modules.register(new BedWarsOverlay(tracker));
        modules.register(new BedWarsGenerators(tracker));
        modules.register(new BedWarsUpgrades(tracker));
        modules.register(new BedWarsFinalKills(tracker));
        modules.register(new BedWarsStats(tracker));
        modules.register(new SkyWarsRefill(tracker));
        modules.register(new ChestTracker(tracker));
        modules.register(new SkyWarsStats(tracker));
        modules.register(new UhcOverlay(tracker));
        modules.register(new UhcEpisodes(tracker));
        modules.register(new UhcBorder(tracker));
        modules.register(new DuelsWinstreak(tracker));
        modules.register(new DuelsStats(tracker));
        MinecraftForge.EVENT_BUS.register(tracker);
        PulseClient.pages().add(new StatisticsPage(tracker));
    }
}

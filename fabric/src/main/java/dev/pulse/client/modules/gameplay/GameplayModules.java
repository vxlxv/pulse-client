package dev.pulse.client.modules.gameplay;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.ModuleManager;
import dev.pulse.client.modules.hosting.ServersTab;

public final class GameplayModules {
    private GameplayModules() { }

    public static void register(ModuleManager modules) {
        Waypoints waypoints = new Waypoints();
        ScreenshotManager screenshots = new ScreenshotManager();
        PackProfiles packs = new PackProfiles();
        ServerFavorites servers = new ServerFavorites();
        modules.register(new AutoArmor());
        modules.register(new InventorySort());
        modules.register(new AutoTool());
        modules.register(new AutoReconnect());
        modules.register(waypoints);
        modules.register(new ToggleSprint());
        modules.register(new ToggleSneak());
        modules.register(screenshots);
        modules.register(packs);
        modules.register(servers);
        modules.register(new CopyCoordinates());
        modules.register(new QuickMessage());
        PulseClient.pages().add(new WaypointsPage(waypoints));
        PulseClient.pages().add(new ScreenshotsPage(screenshots));
        PulseClient.pages().add(new PacksPage(packs));
        PulseClient.pages().add(new ServersTab(PulseClient.host(), new ServersPage(servers)));
    }
}

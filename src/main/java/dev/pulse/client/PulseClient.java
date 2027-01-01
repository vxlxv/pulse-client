package dev.pulse.client;

import dev.pulse.client.modules.track.PlayTime;
import dev.pulse.client.config.ClientSettings;
import dev.pulse.client.config.ConfigManager;
import dev.pulse.client.hud.HudLayouts;
import dev.pulse.client.hud.HudRenderer;
import dev.pulse.client.module.ModuleManager;
import dev.pulse.client.modules.chat.ChatModules;
import dev.pulse.client.modules.combat.CombatModules;
import dev.pulse.client.modules.core.CoreModules;
import dev.pulse.client.modules.cosmetics.CosmeticModules;
import dev.pulse.client.modules.extra.ExtraModules;
import dev.pulse.client.modules.gameplay.GameplayModules;
import dev.pulse.client.modules.hosting.ServerHost;
import dev.pulse.client.modules.hud.HudModules;
import dev.pulse.client.modules.info.InfoModules;
import dev.pulse.client.modules.integration.IntegrationModules;
import dev.pulse.client.modules.minigames.MinigameModules;
import dev.pulse.client.modules.scene.SceneModules;
import dev.pulse.client.modules.screen.ScreenModules;
import dev.pulse.client.modules.social.SocialModules;
import dev.pulse.client.modules.track.TrackModules;
import dev.pulse.client.modules.visual.VisualModules;
import dev.pulse.client.service.Keybinds;
import dev.pulse.client.service.Notifications;
import dev.pulse.client.service.Session;
import dev.pulse.client.service.Tasks;
import dev.pulse.client.smoke.SmokeTest;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.screen.MainMenuScreen;
import dev.pulse.client.update.Updater;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.List;

/** Entry point and the single access point for shared client services. */
@Mod(modid = "pulse", name = "Pulse Client", clientSideOnly = true, useMetadata = true, acceptedMinecraftVersions = "[1.8.9]")
public class PulseClient {
    private static ModuleManager modules;
    private static ConfigManager config;
    private static ClientSettings settings;
    private static HudLayouts layouts;
    private static ServerHost host;
    private static Updater updater;
    private static String version = "dev";
    private static final Notifications NOTIFICATIONS = new Notifications();
    private static final Session SESSION = new Session();
    private static final List<MenuPage> PAGES = new ArrayList<>();

    public static ModuleManager modules() { return modules; }
    public static ConfigManager config() { return config; }
    public static ClientSettings settings() { return settings; }
    public static HudLayouts layouts() { return layouts; }
    public static ServerHost host() { return host; }
    public static Notifications notifications() { return NOTIFICATIONS; }
    public static Session session() { return SESSION; }
    public static String version() { return version; }

    /** Extra pages in the Pulse menu sidebar. Add to this list from a registrar. */
    public static List<MenuPage> pages() { return PAGES; }

    @Mod.EventHandler public void init(FMLInitializationEvent event) {
        version = net.minecraftforge.fml.common.Loader.instance().activeModContainer().getVersion();
        settings = new ClientSettings();
        host = new ServerHost(Minecraft.getMinecraft().mcDataDir.toPath().resolve("pulse").resolve("server"), settings.hosting);
        modules = new ModuleManager(MinecraftForge.EVENT_BUS::register, MinecraftForge.EVENT_BUS::unregister);
        CoreModules.register(modules);
        HudModules.register(modules);
        CosmeticModules.register(modules);
        VisualModules.register(modules);
        CombatModules.register(modules);
        GameplayModules.register(modules);
        ChatModules.register(modules);
        SocialModules.register(modules);
        SceneModules.register(modules);
        ScreenModules.register(modules);
        InfoModules.register(modules);
        TrackModules.register(modules);
        ExtraModules.register(modules);
        MinigameModules.register(modules);
        IntegrationModules.register(modules);

        config = new ConfigManager(Minecraft.getMinecraft().mcDataDir.toPath().resolve("pulse"), modules, settings.groups(), Tasks.io());
        config.load();
        layouts = new HudLayouts(config.root().resolve("layouts.json"), modules, Tasks.io());

        updater = new Updater(config.root().resolve("update"), net.minecraftforge.fml.common.Loader.instance().activeModContainer().getSource());
        if (settings.autoUpdate.on() && (!Boolean.getBoolean("pulse.smoke") || Boolean.getBoolean("pulse.testUpdate"))) updater.start();

        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new HudRenderer());
        MinecraftForge.EVENT_BUS.register(new Keybinds());
        if (Boolean.getBoolean("pulse.smoke")) MinecraftForge.EVENT_BUS.register(new SmokeTest());
    }

    /** Called by the mixin on Minecraft.shutdownMinecraftApplet. */
    public static void onShutdown() {
        if (config != null) config.saveNow();
        if (modules != null && modules.get("play_time") instanceof PlayTime) ((PlayTime) modules.get("play_time")).save();
        if (host != null) host.shutdown();
        if (updater != null) updater.installOnExit();
        Tasks.shutdown();
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (SESSION.update()) {
            if (SESSION.server() != null) config.onServerJoined(SESSION.server());
            else if (!SESSION.inWorld()) config.onServerLeft();
        }
        config.tick();
    }

    @SubscribeEvent public void onScreen(GuiOpenEvent event) {
        if (event.gui != null && event.gui.getClass() == GuiMainMenu.class && settings.customMainMenu.on()) event.gui = new MainMenuScreen();
    }
}

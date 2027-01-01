package dev.pulse.client.smoke;

import dev.pulse.client.modules.extra.JumpCounter;
import java.util.function.BooleanSupplier;
import dev.pulse.client.mixin.chat.GuiChatAccessor;
import dev.pulse.client.modules.chat.ChatCalculator;
import dev.pulse.client.modules.hosting.ServerHost;
import com.google.gson.JsonObject;
import dev.pulse.client.PulseClient;
import dev.pulse.client.config.JsonFiles;
import dev.pulse.client.hud.HudModule;
import dev.pulse.client.mixin.chat.GuiNewChatAccessor;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.modules.chat.ChatTabs;
import dev.pulse.client.modules.gameplay.InventorySort;
import dev.pulse.client.modules.gameplay.PackProfiles;
import dev.pulse.client.modules.screen.InventorySearch;
import dev.pulse.client.modules.social.SocialModules;
import dev.pulse.client.modules.visual.Freelook;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import dev.pulse.client.setting.Setting;
import dev.pulse.client.setting.TextSetting;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.screen.HudEditorScreen;
import dev.pulse.client.ui.screen.MainMenuScreen;
import dev.pulse.client.ui.screen.PulseMenuScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.Display;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Drives the real client when started with -Dpulse.smoke=true: opens every screen, joins a flat world, cycles every
 * module, checks persistence, takes screenshots, and writes smoke-result.txt. Never active for players.
 */
public final class SmokeTest {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final Deque<Runnable> steps = new ArrayDeque<>();
    private final List<String> failures = Collections.synchronizedList(new ArrayList<>());
    private final List<Module> initiallyOn = new ArrayList<>();
    private final List<Long> frameTimes = new ArrayList<>();
    private final StringBuilder performance = new StringBuilder();
    private boolean measuring;
    private long lastFrame;
    private String pendingShot;
    private int wait = 40;
    private boolean started;

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!started) {
            if (!(mc.currentScreen instanceof MainMenuScreen)) return;
            started = true;
            plan();
        }
        if (wait-- > 0 || pendingShot != null) return;
        Runnable step = steps.poll();
        if (step == null) return;
        wait = 3;
        try {
            step.run();
        } catch (RuntimeException e) {
            failures.add(e.toString());
            e.printStackTrace();
        }
    }

    @SubscribeEvent public void onFrame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            long now = System.nanoTime();
            if (measuring) frameTimes.add(now - lastFrame);
            lastFrame = now;
        }
        if (event.phase != TickEvent.Phase.END || pendingShot == null) return;
        ScreenShotHelper.saveScreenshot(mc.mcDataDir, pendingShot + ".png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        pendingShot = null;
    }

    private void step(int waitAfter, Runnable action) {
        steps.add(() -> {
            wait = waitAfter;
            action.run();
        });
    }

    private void shot(String name) { step(2, () -> pendingShot = name); }

    private void plan() {
        shot("01-main-menu");
        step(12, () -> mc.displayGuiScreen(new PulseMenuScreen(mc.currentScreen)));
        shot("02-mods");
        step(12, () -> ((PulseMenuScreen) mc.currentScreen).show("Settings"));
        shot("03-settings");
        step(2, () -> {
            PulseClient.settings().accent.palette.set("Emerald");
            mc.displayGuiScreen(new PulseMenuScreen(null));
        });
        shot("02-accent-mods");
        step(2, () -> mc.displayGuiScreen(settings("Interface")));
        shot("03-accent-settings");
        step(2, () -> mc.displayGuiScreen(new MainMenuScreen()));
        shot("04-accent-main-menu");
        step(2, () -> PulseClient.settings().accent.palette.reset());
        int index = 0;
        for (MenuPage page : PulseClient.pages()) {
            step(12, () -> mc.displayGuiScreen(new PulseMenuScreen(null, page)));
            shot("page-" + index++ + "-" + page.title().toLowerCase().replace(' ', '-'));
        }
        step(0, () -> mc.launchIntegratedServer("smoke", "smoke", new WorldSettings(1, WorldSettings.GameType.SURVIVAL, false, false, WorldType.FLAT)));
        steps.add(this::awaitWorld);
    }

    /** The settings, opened at one of their tabs. */
    private PulseMenuScreen settings(String tab) {
        PulseMenuScreen menu = new PulseMenuScreen(null);
        menu.show("Settings");
        try {
            java.lang.reflect.Field page = PulseMenuScreen.class.getDeclaredField("current");
            page.setAccessible(true);
            java.lang.reflect.Field field = page.get(menu).getClass().getDeclaredField("tab");
            field.setAccessible(true);
            field.set(page.get(menu), tab);
        } catch (ReflectiveOperationException e) {
            failures.add(e.toString());
        }
        return menu;
    }

    private void awaitWorld() {
        if (mc.thePlayer == null || mc.currentScreen != null && !(mc.currentScreen instanceof net.minecraft.client.gui.GuiIngameMenu)) {
            steps.addFirst(this::awaitWorld);
            return;
        }
        mc.gameSettings.pauseOnLostFocus = false;
        mc.displayGuiScreen(null);
        equipPlayer();
        // PULSE_SMOKE_PART=host ./smoke.sh: only the cosmetics and hosting a server.
        if ("host".equals(System.getenv("PULSE_SMOKE_PART"))) {
            planCosmetics();
            planHost();
            step(0, this::finish);
            return;
        }
        for (Module module : PulseClient.modules().all()) if (module.isEnabled()) initiallyOn.add(module);
        for (Module module : PulseClient.modules().all()) {
            step(3, () -> {
                boolean before = module.isEnabled();
                module.toggle();
                check(module.isEnabled() != before, module.id() + " did not toggle");
            });
            step(1, () -> {
                boolean expected = !initiallyOn.contains(module);
                check(module.isEnabled() == expected, module.id() + " was switched off while running");
                module.setEnabled(!expected);
            });
        }
        step(20, () -> {
            for (Module module : PulseClient.modules().all()) if (module instanceof HudModule) module.setEnabled(true);
        });
        shot("10-hud");
        step(10, () -> mc.displayGuiScreen(new HudEditorScreen(null)));
        shot("11-hud-editor");
        step(1, this::checkDefaultPositions);
        step(10, () -> mc.displayGuiScreen(new PulseMenuScreen(null)));
        shot("12-menu-in-game");
        step(2, () -> mc.displayGuiScreen(null));
        step(20, () -> {
            for (Module module : PulseClient.modules().all()) module.setEnabled(true);
        });
        shot("13-everything-on");
        step(6, () -> {
            mc.thePlayer.addChatMessage(new ChatComponentText("\u00a7a[VIP] Steve\u00a7f: trading 3 diamonds, meet me at 192.168.0.12"));
            mc.thePlayer.addChatMessage(new ChatComponentText("\u00a7eThe game starts in \u00a7c5\u00a7e seconds!"));
            mc.thePlayer.addChatMessage(new ChatComponentText(mc.getSession().getUsername() + " whispers to you: hello"));
            mc.displayGuiScreen(new GuiChat());
        });
        shot("14-chat");
        step(2, () -> mc.displayGuiScreen(null));
        planPerformance();
        planVisuals();
        planInventory();
        planFeatures();
        planCombat();
        planMinigames();
        planExtras();
        planTrack();
        planMore();
        planDisplays();
        // Ends with every module switched on, as the check below expects.
        planScene();
        step(20, () -> PulseClient.config().saveNow());
        step(2, () -> {
            JsonObject saved = JsonFiles.read(PulseClient.config().root().resolve("profiles/Default.json"));
            check(saved != null, "profile was not saved");
            if (saved == null) return;
            for (Module module : PulseClient.modules().all()) {
                JsonObject stored = saved.getAsJsonObject("modules").getAsJsonObject(module.id());
                check(stored != null && stored.get("enabled").getAsBoolean() == module.isEnabled(), module.id() + " state was not saved");
                check(module.isEnabled(), module.id() + " did not stay enabled");
            }
            PulseClient.config().resetActiveProfile();
            PulseClient.config().load();
            for (Module module : PulseClient.modules().all()) check(module.isEnabled(), module.id() + " was not restored");
        });
        step(0, this::finish);
    }

    private void planCosmetics() {
        step(30, () -> onServer(player -> {
            player.setCurrentItemOrArmor(4, null);
            player.setCurrentItemOrArmor(3, null);
            player.getServerForPlayer().setWorldTime(6000);
        }));
        for (String place : new String[] {"On the forehead", "Over the mouth"}) {
            boolean forehead = place.startsWith("On");
            step(25, () -> {
                only("cape", "bandana");
                ((ModeSetting) setting("cape", "design")).set(forehead ? "Royal" : "Aurora");
                ((ModeSetting) setting("bandana", "design")).set(forehead ? "Classic Red" : "Flames");
                ((ModeSetting) setting("bandana", "wear")).set(place);
                mc.gameSettings.thirdPersonView = 1;
                mc.thePlayer.rotationYaw = 200;
                mc.thePlayer.rotationPitch = 5;
            });
            shot("90-cosmetics-back-" + (forehead ? 1 : 2));
            step(15, () -> { mc.gameSettings.thirdPersonView = 2; });
            shot("91-cosmetics-front-" + (forehead ? 1 : 2));
        }
        step(20, () -> {
            mc.gameSettings.thirdPersonView = 0;
            mc.displayGuiScreen(new PulseMenuScreen(null));
            ((PulseMenuScreen) mc.currentScreen).show("Cosmetics");
        });
        shot("92-cosmetics-page");
        step(5, () -> mc.displayGuiScreen(null));
    }

    /** Hosts a real server with Mojang's file. It is still running at the end, so closing the game has to stop it. */
    private void planHost() {
        ServerHost host = PulseClient.host();
        step(10, () -> openPage("Servers"));
        shot("95-host-setup");
        step(5, () -> {
            host.acceptEula();
            host.start();
        });
        shot("96-host-start");
        until(() -> host.isRunning() || host.isOff(), () -> check(host.isRunning(), "the server did not start: " + host.problem()));
        step(30, () -> host.command("say Hello from the console"));
        shot("97-host-running");
        step(5, host::stop);
        until(host::isOff, () -> check(host.problem().isEmpty(), "stopping the server ended with: " + host.problem()));
        step(5, host::start);
        until(() -> host.isRunning() || host.isOff(), () -> check(host.isRunning(), "the server did not start again: " + host.problem()));
        step(5, () -> {
            if (host.isRunning()) host.join();
        });
        until(() -> !host.isRunning() || !host.players().isEmpty() && mc.theWorld != null && mc.thePlayer != null && mc.currentScreen == null, () -> check(!host.players().isEmpty(), "joining the own server failed"));
        step(60, () -> openPage("Servers"));
        shot("98-host-joined");
        for (String state : new String[] {"PUBLIC", "BLOCKED"}) {
            step(5, () -> pretend(host, state));
            shot("99-host-" + state.toLowerCase(Locale.ROOT));
        }
        step(5, () -> pretend(host, "PRIVATE"));
    }

    /** Only for pictures: the test must never open a port on the real router. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void pretend(ServerHost host, String reach) {
        try {
            java.lang.reflect.Field field = ServerHost.class.getDeclaredField("reach");
            field.setAccessible(true);
            field.set(host, Enum.valueOf((Class) field.getType(), reach));
            field = ServerHost.class.getDeclaredField("publicAddress");
            field.setAccessible(true);
            field.set(host, "203.0.113.7");
            field = ServerHost.class.getDeclaredField("reachProblem");
            field.setAccessible(true);
            field.set(host, "Your router does not answer. Switch on UPnP in its settings, or forward TCP port 25565 to 192.168.0.12 in its settings");
        } catch (ReflectiveOperationException e) {
            failures.add(e.toString());
        }
    }

    private void openPage(String page) {
        mc.displayGuiScreen(new PulseMenuScreen(null));
        ((PulseMenuScreen) mc.currentScreen).show(page);
    }

    private void until(BooleanSupplier ready, Runnable action) {
        steps.add(() -> {
            if (ready.getAsBoolean()) action.run();
            else steps.addFirst(() -> repeat(ready, action));
        });
    }

    private void repeat(BooleanSupplier ready, Runnable action) {
        if (ready.getAsBoolean()) action.run();
        else steps.addFirst(() -> repeat(ready, action));
    }

    /** Compares frame times without Pulse modules, with the default ones and with all of them. */
    private void planPerformance() {
        step(20, () -> {
            PulseClient.settings().limitUnfocused.set(false);
            mc.gameSettings.enableVsync = false;
            mc.gameSettings.limitFramerate = 260;
            Display.setVSyncEnabled(false);
        });
        measure("all off", module -> false);
        measure("defaults", Module::enabledByDefault);
        measure("all on", module -> !module.id().equals("idle_saver")); // it limits the frame rate of a test without input
        measure("all off again", module -> false);
        step(5, () -> {
            for (Module module : PulseClient.modules().all()) module.setEnabled(true);
        });
    }

    /** Displays of different minigames are never visible together and may share a place. */
    private static boolean differentGames(Module a, Module b) {
        return a.category() == Category.MINIGAMES && b.category() == Category.MINIGAMES
                && !a.id().substring(0, a.id().indexOf('_')).equals(b.id().substring(0, b.id().indexOf('_')));
    }

    /** At Full HD with automatic GUI scale, no two HUD elements may cover each other by default. */
    private void checkDefaultPositions() {
        List<HudModule> elements = new ArrayList<>();
        for (Module module : PulseClient.modules().all()) if (module instanceof HudModule && !((HudModule) module).placesItself()) elements.add((HudModule) module);
        for (int i = 0; i < elements.size(); i++) {
            HudModule a = elements.get(i);
            for (HudModule b : elements.subList(i + 1, elements.size())) {
                if (differentGames(a, b)) continue;
                float x = Math.min(a.x(640, true) + a.width(true), b.x(640, true) + b.width(true)) - Math.max(a.x(640, true), b.x(640, true));
                float y = Math.min(a.y(360, true) + a.height(true), b.y(360, true) + b.height(true)) - Math.max(a.y(360, true), b.y(360, true));
                check(x <= 0 || y <= 0, a.id() + " and " + b.id() + " overlap by " + x + " x " + y);
            }
        }
    }

    private void measure(String label, Predicate<Module> enabled) {
        step(30, () -> {
            for (Module module : PulseClient.modules().all()) module.setEnabled(enabled.test(module));
        });
        step(80, () -> {
            frameTimes.clear();
            measuring = true;
        });
        step(0, () -> {
            measuring = false;
            Collections.sort(frameTimes);
            double median = frameTimes.get(frameTimes.size() / 2) / 1e6;
            double slow = frameTimes.get(frameTimes.size() * 99 / 100) / 1e6;
            performance.append(String.format(Locale.ROOT, "%-14s %5d frames  median %.2f ms  99%% %.2f ms%n", label, frameTimes.size(), median, slow));
        });
    }

    /** The same dark, rainy scene without and with the visual modules. */
    private void planVisuals() {
        String[] shown = {"hitboxes", "crosshair", "dynamic_lights"};
        step(60, () -> {
            for (Module module : PulseClient.modules().all()) module.setEnabled(false);
            mc.thePlayer.inventory.currentItem = 2;
            onServer(player -> {
                World world = player.worldObj;
                world.setWorldTime(18000);
                world.getWorldInfo().setRaining(true);
                world.getWorldInfo().setRainTime(6000);
                player.inventory.mainInventory[2] = new ItemStack(Blocks.torch);
                player.playerNetServerHandler.setPlayerLocation(player.posX, player.posY, player.posZ, 0, 15);
                for (int i = 0; i < 3; i++) {
                    EntityPig pig = new EntityPig(world);
                    pig.setPosition(player.posX - 2 + i * 2, player.posY, player.posZ + 5);
                    world.spawnEntityInWorld(pig);
                }
            });
        });
        shot("20-visual-off");
        step(30, () -> {
            for (String id : shown) PulseClient.modules().get(id).setEnabled(true);
        });
        shot("21-dynamic-light-hitboxes");
        step(40, () -> {
            for (Module module : PulseClient.modules().all()) if (module.category() == Category.VISUAL) module.setEnabled(true);
        });
        shot("22-visual-on");
        step(20, () -> PulseClient.modules().get("zoom").onBindPressed());
        shot("23-zoom");
        step(20, () -> {
            PulseClient.modules().get("zoom").onBindReleased();
            for (Module module : PulseClient.modules().all()) module.setEnabled(true);
        });
    }

    /** Lets the automation modules act on a real inventory, confirmed by the integrated server. */
    private void planInventory() {
        step(10, () -> {
            for (Module module : PulseClient.modules().all()) module.setEnabled(false);
            PulseClient.modules().get("waypoints").setEnabled(true);
            mc.thePlayer.rotationPitch = 0;
            PulseClient.modules().get("waypoints").onBindPressed();
            mc.thePlayer.setPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ - 12);
            onServer(player -> {
                player.inventory.mainInventory[14] = new ItemStack(Items.diamond_helmet);
                player.inventory.mainInventory[30] = new ItemStack(Items.arrow, 30);
            });
        });
        shot("30-waypoint");
        step(60, () -> {
            PulseClient.modules().get("auto_armor").setEnabled(true);
            mc.displayGuiScreen(new GuiInventory(mc.thePlayer));
        });
        step(2, () -> onServer(player -> {
            check(player.inventory.armorInventory[3].getItem() == Items.diamond_helmet, "auto_armor did not equip the better helmet");
            check(player.inventory.mainInventory[14] != null && player.inventory.mainInventory[14].getItem() == Items.golden_helmet, "auto_armor lost the old helmet");
        }));
        step(120, () -> {
            PulseClient.modules().get("inventory_sort").setEnabled(true);
            ((InventorySort) PulseClient.modules().get("inventory_sort")).start((GuiInventory) mc.currentScreen);
        });
        shot("31-sorted");
        step(5, () -> onServer(player -> {
            ItemStack[] items = player.inventory.mainInventory;
            check(items[9] != null && items[9].getItem() == Items.arrow && items[9].stackSize == 64, "inventory_sort did not merge arrows into the first slot");
            check(items[10] != null && items[10].getItem() == Items.arrow && items[10].stackSize == 13, "inventory_sort left no partial stack");
            check(player.inventory.getItemStack() == null, "inventory_sort left an item on the cursor");
        }));
        step(5, () -> {
            mc.displayGuiScreen(null);
            for (Module module : PulseClient.modules().all()) module.setEnabled(true);
        });
        for (String page : new String[] {"Waypoints", "Screenshots", "Packs", "Servers", "Spotify", "Discord"}) {
            step(25, () -> {
                PulseClient.modules().get("stream_mode").setEnabled(false);
                PulseMenuScreen menu = new PulseMenuScreen(null);
                mc.displayGuiScreen(menu);
                menu.show(page);
            });
            shot("40-" + page.toLowerCase());
        }
        step(10, () -> {
            mc.displayGuiScreen(null);
            PulseClient.modules().get("stream_mode").setEnabled(true);
        });
    }

    /** Uses the remaining modules the way a player would and checks the effect. */
    private void planFeatures() {
        KeyBinding attack = mc.gameSettings.keyBindAttack;
        KeyBinding sprint = mc.gameSettings.keyBindSprint;
        step(20, () -> {
            for (Module module : PulseClient.modules().all()) module.setEnabled(false);
            onServer(player -> {
                player.worldObj.getWorldInfo().setRaining(false);
                player.inventory.mainInventory[3] = new ItemStack(Items.diamond_shovel);
            });
        });
        step(8, () -> {
            PulseClient.modules().get("auto_tool").setEnabled(true);
            mc.thePlayer.inventory.currentItem = 0;
            mc.thePlayer.rotationPitch = 90;
            KeyBinding.setKeyBindState(attack.getKeyCode(), true);
        });
        step(5, () -> {
            check(mc.thePlayer.inventory.currentItem == 3, "auto_tool did not select the shovel");
            KeyBinding.setKeyBindState(attack.getKeyCode(), false);
        });
        step(5, () -> {
            check(mc.thePlayer.inventory.currentItem == 0, "auto_tool did not switch back");
            mc.thePlayer.rotationPitch = 0;
            PulseClient.modules().get("toggle_sprint").setEnabled(true);
        });
        step(2, () -> {
            check(sprint.isKeyDown(), "toggle_sprint does not hold the key");
            PulseClient.modules().get("toggle_sprint").setEnabled(false);
            check(!sprint.isKeyDown(), "toggle_sprint did not release the key");
        });
        step(2, () -> {
            int alias = mc.fontRendererObj.getStringWidth("You");
            check(mc.fontRendererObj.getStringWidth(mc.getSession().getUsername()) != alias, "name is masked without stream_mode");
            PulseClient.modules().get("stream_mode").setEnabled(true);
            check(mc.fontRendererObj.getStringWidth(mc.getSession().getUsername()) == alias, "stream_mode does not mask the name");
            PulseClient.modules().get("stream_mode").setEnabled(false);
        });
        step(2, () -> {
            mc.ingameGUI.getChatGUI().clearChatMessages();
            mc.thePlayer.addChatMessage(new ChatComponentText("<Steve> hello"));
            mc.thePlayer.addChatMessage(new ChatComponentText("Alex joined the game"));
            GuiNewChatAccessor chat = (GuiNewChatAccessor) mc.ingameGUI.getChatGUI();
            ChatTabs tabs = PulseClient.modules().get(ChatTabs.class);
            tabs.setEnabled(true);
            tabs.select(1);
            check(chat.pulse$drawn().size() == 1 && chat.pulse$history().size() == 2, "chat_tabs does not filter");
            tabs.setEnabled(false);
            check(chat.pulse$drawn().size() == 2, "chat_tabs did not restore the chat");
            PulseClient.modules().get("chat_timestamps").setEnabled(true);
            check(chat.pulse$drawn().get(0).getChatComponent().getUnformattedText().contains("["), "chat_timestamps shows no time");
        });
        step(10, () -> {
            PackProfiles packs = PulseClient.modules().get(PackProfiles.class);
            packs.put("Smoke");
            packs.apply("Smoke");
        });
        step(30, () -> {
            for (String id : new String[] {"tab_list", "bars", "low_fire", "pumpkin_overlay", "scoreboard_style", "auto_reconnect", "waypoints"}) {
                PulseClient.modules().get(id).setEnabled(true);
            }
            SocialModules.friends().put(mc.getSession().getUsername(), "", "", false);
            BossStatus.bossName = "Ender Dragon";
            BossStatus.healthScale = 0.6f;
            BossStatus.statusBarTime = 100_000;
            mc.ingameGUI.setRecordPlaying("Action bar message", false);
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindPlayerList.getKeyCode(), true);
            onServer(player -> {
                player.inventory.armorInventory[3] = new ItemStack(Blocks.pumpkin);
                player.worldObj.getScoreboard().setObjectiveInDisplaySlot(0, player.worldObj.getScoreboard().getObjective("smoke"));
                player.setFire(4);
            });
        });
        shot("50-overlays");
        step(3, () -> {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindPlayerList.getKeyCode(), false);
            mc.setServerData(new ServerData("Test", "127.0.0.1:1", false));
        });
        step(5, () -> mc.displayGuiScreen(new GuiDisconnected(null, "disconnect.lost", new ChatComponentText("Timed out"))));
        shot("51-reconnect");
        step(5, () -> mc.displayGuiScreen(new GuiDisconnected(null, "disconnect.lost", new ChatComponentText("You are banned from this server"))));
        shot("52-banned");
        step(40, () -> {
            mc.setServerData(null);
            BossStatus.statusBarTime = 0;
            mc.displayGuiScreen(null);
            onServer(player -> player.attackEntityFrom(DamageSource.outOfWorld, 1000));
        });
        step(20, () -> {
            JsonObject waypoints = JsonFiles.read(PulseClient.config().root().resolve("waypoints.json"));
            check(waypoints != null && waypoints.toString().contains("Last death"), "waypoints did not mark the death");
            mc.thePlayer.respawnPlayer();
            mc.displayGuiScreen(null);
        });
        step(20, () -> {
            for (Module module : PulseClient.modules().all()) module.setEnabled(true);
        });
    }

    /** A real fight with a zombie, then the camera and item effects. */
    private static void only(String... ids) {
        List<String> wanted = Arrays.asList(ids);
        for (Module module : PulseClient.modules().all()) module.setEnabled(false);
        for (Module module : PulseClient.modules().all()) module.setEnabled(wanted.contains(module.id()));
        for (String id : ids) if (PulseClient.modules().get(id) == null) throw new IllegalStateException(id);
    }

    private void planTrack() {
        String[] track = {"play_time", "distance_travelled", "death_counter", "cps_graph", "speed_graph", "spawn_compass", "portal_coordinates", "enchantment_display", "countdown"};
        step(30, () -> {
            only(track);
            PulseClient.modules().get("countdown").onBindPressed();
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), true);
        });
        step(5, () -> KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), false));
        step(5, () -> {
            for (String id : track) check(((HudModule) PulseClient.modules().get(id)).hasContent() || id.equals("enchantment_display"), id + " shows nothing");
        });
        shot("94-track");
        step(5, () -> mc.displayGuiScreen(new HudEditorScreen(null)));
        shot("94-track-editor");
        step(5, () -> mc.displayGuiScreen(null));
    }

    private void planDisplays() {
        String[] displays = {"notes", "sleep_timer", "daylight_bar", "height_meter", "jump_counter", "hit_accuracy", "health_log", "game_info"};
        step(10, () -> {
            only(displays);
            PulseClient.modules().get("air_timer").setEnabled(true);
            ((TextSetting) setting("notes", "line1")).set("Bring torches");
        });
        step(3, () -> KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), true));
        step(12, () -> KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), false));
        step(10, () -> onServer(player -> player.setHealth(15)));
        step(5, () -> {
            for (String id : displays) check(((HudModule) PulseClient.modules().get(id)).hasContent(), id + " shows nothing");
            check(!((HudModule) PulseClient.modules().get("air_timer")).hasContent(), "air_timer shows on land");
            check(((JumpCounter) PulseClient.modules().get("jump_counter")).jumps() == 1, "jump_counter counted " + ((JumpCounter) PulseClient.modules().get("jump_counter")).jumps());
        });
        shot("89-displays");
        step(5, () -> mc.displayGuiScreen(new HudEditorScreen(null)));
        shot("89-displays-editor");
        step(5, () -> mc.displayGuiScreen(null));
        step(5, () -> onServer(player -> player.setHealth(player.getMaxHealth())));
    }

    /** The modules of 1.6: messages, guides for building, effects and alerts. */
    private void planMore() {
        List<ItemStack> kept = new ArrayList<>();
        step(8, () -> {
            only("whisper_alert", "hide_join_messages", "chat_emotes");
            mc.ingameGUI.getChatGUI().clearChatMessages();
            chat("Alex joined the game");
            chat("Alex whispers to you: hello");
            mc.displayGuiScreen(new GuiChat("I :heart: Pulse :star: :shrug:"));
        });
        shot("85-messages");
        step(5, () -> {
            check(((GuiNewChatAccessor) mc.ingameGUI.getChatGUI()).pulse$drawn().size() == 1, "hide_join_messages leaves " + ((GuiNewChatAccessor) mc.ingameGUI.getChatGUI()).pulse$drawn().size() + " lines");
            check(typed().startsWith("I \u2764 Pulse \u2605"), "chat_emotes wrote " + typed());
            mc.displayGuiScreen(null);
            only("circle_guide", "build_grid", "mirror_guide", "motion_trail", "landing_ring");
            turn(200, 50);
        });
        step(5, () -> {
            PulseClient.modules().get("circle_guide").onBindPressed();
            PulseClient.modules().get("mirror_guide").onBindPressed();
            turn(215, 40);
        });
        shot("86-guides");
        step(6, () -> {
            mc.gameSettings.thirdPersonView = 1;
            ((NumberSetting) setting("landing_ring", "minimum")).set(0.5);
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), true);
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), true);
        });
        step(9, () -> KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), false));
        shot("86-trail");
        step(5, () -> {
            mc.gameSettings.thirdPersonView = 0;
            only("speed_lines", "color_filter", "hotbar_style", "watermark", "ambient_particles", "level_effect");
            ((NumberSetting) setting("speed_lines", "from")).set(3.0);
        });
        step(8, () -> onServer(player -> player.addExperienceLevel(1)));
        shot("87-effects");
        step(5, () -> {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), false);
            only("inventory_full_alert", "low_stack_alert", "night_alert");
            onServer(player -> {
                player.worldObj.setWorldTime(12530);
                kept.addAll(Arrays.asList(player.inventory.mainInventory));
                for (int i = 0; i < 36; i++) player.inventory.mainInventory[i] = new ItemStack(Blocks.cobblestone, 64);
                player.inventory.mainInventory[player.inventory.currentItem] = new ItemStack(Blocks.torch, 9);
            });
        });
        step(45, () -> onServer(player -> player.inventory.mainInventory[player.inventory.currentItem] = new ItemStack(Blocks.torch, 8)));
        shot("88-alerts");
        step(5, () -> onServer(player -> {
            for (int i = 0; i < 36; i++) player.inventory.mainInventory[i] = kept.get(i);
            player.worldObj.setWorldTime(6000);
        }));
    }

    private String typed() { return ((GuiChatAccessor) mc.currentScreen).pulse$input().getText(); }

    /** The modules of 1.5: chat, markings in the world, particles and picture overlays. */
    private void planExtras() {
        List<IChatComponent> history = new ArrayList<>();
        step(5, () -> {
            only("compact_chat", "chat_mentions", "chat_word_filter", "chat_calculator");
            ((TextSetting) setting("chat_word_filter", "words")).set("cheap gold");
            mc.ingameGUI.getChatGUI().clearChatMessages();
            for (int i = 0; i < 3; i++) chat("<Alex> the same again");
            chat("<Alex> hello " + mc.getSession().getUsername());
            chat("<Bob> cheap gold at my shop");
            mc.displayGuiScreen(new GuiChat("=3s+12"));
        });
        shot("90-chat");
        step(5, () -> {
            for (ChatLine line : ((GuiNewChatAccessor) mc.ingameGUI.getChatGUI()).pulse$history()) history.add(line.getChatComponent());
            check(history.size() == 3, "compact_chat keeps " + history.size() + " messages instead of 3");
            check(((GuiNewChatAccessor) mc.ingameGUI.getChatGUI()).pulse$drawn().size() == 2, "the chat draws " + ((GuiNewChatAccessor) mc.ingameGUI.getChatGUI()).pulse$drawn().size() + " lines instead of 2");
            check(((ChatCalculator) PulseClient.modules().get("chat_calculator")).result().equals("= 204"), "chat_calculator shows nothing");
            mc.displayGuiScreen(null);
            only("breadcrumbs", "ruler", "light_overlay", "item_labels", "copy_coordinates");
            ((NumberSetting) setting("light_overlay", "radius")).set(12.0);
            turn(0, 35);
            onServer(player -> {
                World world = player.worldObj;
                for (Object entity : new ArrayList<>(world.loadedEntityList)) if (entity instanceof EntityLiving || entity instanceof EntityItem) ((Entity) entity).setDead();
                world.setWorldTime(18000);
                ItemStack sword = new ItemStack(Items.diamond_sword);
                sword.setItemDamage(620);
                ItemStack pickaxe = new ItemStack(Items.iron_pickaxe);
                pickaxe.setItemDamage(225);
                player.inventory.mainInventory[0] = sword;
                player.inventory.mainInventory[1] = pickaxe;
                player.inventory.mainInventory[10] = new ItemStack(Items.golden_apple);
                player.inventory.mainInventory[11] = new ItemStack(Items.golden_apple, 1, 1);
                EntityItem apples = new EntityItem(world, player.posX + 1, player.posY, player.posZ + 5, new ItemStack(Items.golden_apple, 3));
                apples.setPickupDelay(2000);
                world.spawnEntityInWorld(apples);
            });
        });
        step(10, () -> {
            PulseClient.modules().get("ruler").onBindPressed();
            PulseClient.modules().get("copy_coordinates").onBindPressed();
            check(GuiScreen.getClipboardString().matches("-?\\d+ -?\\d+ -?\\d+"), "copy_coordinates copied " + GuiScreen.getClipboardString());
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), true);
        });
        step(20, () -> {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), false);
            turn(40, 35);
        });
        step(10, () -> {
            PulseClient.modules().get("ruler").onBindPressed();
            turn(180, 25);
        });
        shot("91-breadcrumbs");
        step(5, () -> turn(20, 20));
        shot("91-ruler-light");
        step(30, () -> {
            only("particle_aura", "step_particles", "vignette", "night_light", "cinema_bars", "photo_grid", "durability_numbers");
            mc.gameSettings.thirdPersonView = 1;
        });
        shot("92-overlays");
        step(10, () -> {
            mc.gameSettings.thirdPersonView = 0;
            only("rarity_colors", "durability_numbers");
            mc.displayGuiScreen(new GuiInventory(mc.thePlayer));
        });
        shot("93-slots");
        step(5, () -> mc.displayGuiScreen(null));
    }

    private void chat(String text) { mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(text)); }

    private void turn(float yaw, float pitch) {
        mc.thePlayer.rotationYaw = yaw;
        mc.thePlayer.rotationPitch = pitch;
    }

    /** World, appearance and inventory modules. */
    private void planScene() {
        step(30, () -> {
            only("block_outline", "hand_position", "time_changer", "sky_color", "tnt_timer", "chunk_borders", "item_size", "beacon_beams", "hit_particles", "server_tps", "paper_doll", "inventory_hud", "block_counter", "pickup_log", "vanilla_hud");
            sidebar("Scene", "test");
            ((NumberSetting) setting("time_changer", "hour")).set(19.0);
            mc.thePlayer.inventory.currentItem = 7;
            mc.thePlayer.rotationYaw = 0;
            mc.thePlayer.rotationPitch = 30;
            onServer(player -> {
                World world = player.worldObj;
                for (Object entity : new ArrayList<>(world.loadedEntityList)) if (entity instanceof EntityLiving || entity instanceof EntityItem) ((Entity) entity).setDead();
                player.inventory.mainInventory[7] = new ItemStack(Blocks.wool, 12, 10);
                world.setBlockState(new BlockPos(player.posX, player.posY, player.posZ + 2), Blocks.gold_block.getDefaultState());
                EntityItem diamonds = new EntityItem(world, player.posX, player.posY, player.posZ, new ItemStack(Items.diamond, 3));
                diamonds.setPickupDelay(10);
                EntityTNTPrimed tnt = new EntityTNTPrimed(world, player.posX - 2, player.posY, player.posZ + 4, player);
                tnt.fuse = 70;
                world.spawnEntityInWorld(tnt);
                world.spawnEntityInWorld(diamonds);
            });
        });
        step(30, () -> check(((HudModule) PulseClient.modules().get("pickup_log")).hasContent(), "pickup_log did not notice the diamonds"));
        step(0, this::checkPlaces);
        shot("80-scene");
        step(5, () -> onServer(player -> {
            for (Object entity : new ArrayList<>(player.worldObj.loadedEntityList)) if (entity instanceof EntityTNTPrimed) ((Entity) entity).setDead();
        }));
        step(20, () -> {
            check(((HudModule) PulseClient.modules().get("server_tps")).hasContent(), "server_tps has no data");
            check(Math.abs(mc.theWorld.getCelestialAngle(0) - mc.theWorld.provider.calculateCelestialAngle(13000, 0)) < 0.001, "time_changer does not change the sky");
            only("cape", "halo", "own_nametag", "nametag_style", "entity_shadows", "fov_effects", "view_bobbing", "armor_alert");
            mc.gameSettings.thirdPersonView = 1;
            mc.thePlayer.rotationPitch = 10;
        });
        shot("81-cape");
        step(20, () -> {
            only("day_counter", "light_level", "chunk_info", "rotation", "server_address", "player_count", "inventory_space", "health_display", "protection_display", "xp_info", "real_time", "target_block", "weather_info");
            mc.gameSettings.thirdPersonView = 0;
            mc.thePlayer.rotationPitch = 30;
        });
        step(0, this::checkPlaces);
        shot("84-information");
        step(20, () -> {
            only("hide_armor", "stuck_arrows", "halo", "own_nametag", "entity_distance");
            for (Setting<?> option : PulseClient.modules().get("halo").settings()) if (option.id().equals("style")) ((ModeSetting) option).set("Hat");
            mc.gameSettings.thirdPersonView = 2;
        });
        shot("82-hat-no-armor");
        step(12, () -> {
            mc.gameSettings.thirdPersonView = 0;
            only("drop_protection");
            mc.thePlayer.inventory.currentItem = 0;
        });
        step(12, () -> mc.thePlayer.dropOneItem(false));
        step(12, () -> {
            check(mc.thePlayer.getHeldItem() != null, "drop_protection let the sword go");
            mc.thePlayer.dropOneItem(false);
            mc.thePlayer.dropOneItem(false);
        });
        step(5, () -> {
            check(mc.thePlayer.getHeldItem() == null, "drop_protection blocks the second press");
            only("menu_background", "inventory_search", "item_details", "food_tooltip", "sound_filter", "health_alert", "effect_alert", "disconnect_confirm");
            mc.displayGuiScreen(new GuiInventory(mc.thePlayer));
        });
        step(5, () -> {
            check(mc.thePlayer.inventory.mainInventory[6] != null, "no food for the tooltip");
            List<String> tooltip = mc.thePlayer.inventory.mainInventory[6].getTooltip(mc.thePlayer, false);
            check(tooltip.toString().contains("Saturation +12.8"), "food_tooltip is missing: " + tooltip);
            InventorySearch.open(mc.currentScreen, "wool");
        });
        shot("83-search");
        step(20, () -> {
            mc.displayGuiScreen(null);
            for (Module module : PulseClient.modules().all()) module.setEnabled(true);
        });
    }

    /** Elements that place themselves must not cover each other. */
    private void checkPlaces() {
        float w = new ScaledResolution(mc).getScaledWidth();
        float h = new ScaledResolution(mc).getScaledHeight();
        List<HudModule> shown = new ArrayList<>();
        for (Module module : PulseClient.modules().all()) if (module.isEnabled() && module instanceof HudModule) shown.add((HudModule) module);
        for (HudModule a : shown) for (HudModule b : shown) {
            boolean apart = a == b || a.x(w, true) + a.width(true) <= b.x(w, true) || b.x(w, true) + b.width(true) <= a.x(w, true)
                    || a.y(h, true) + a.height(true) <= b.y(h, true) || b.y(h, true) + b.height(true) <= a.y(h, true);
            check(apart, a.id() + " was placed on " + b.id());
        }
    }

    private static Setting<?> setting(String module, String id) {
        for (Setting<?> setting : PulseClient.modules().get(module).settings()) if (setting.id().equals(id)) return setting;
        throw new IllegalStateException(module + "." + id);
    }

    private void sidebar(String title, String... lines) {
        onServer(player -> {
            Scoreboard scoreboard = player.worldObj.getScoreboard();
            ScoreObjective old = scoreboard.getObjectiveInDisplaySlot(1);
            if (old != null) scoreboard.removeObjective(old);
            ScoreObjective objective = scoreboard.addScoreObjective("game" + player.ticksExisted, IScoreObjectiveCriteria.DUMMY);
            objective.setDisplayName(title);
            for (int i = 0; i < lines.length; i++) {
                // Servers put the text into the prefix and suffix of a team with an invisible name.
                String entry = "\u00a7" + Integer.toHexString(i) + "\u00a7r";
                ScorePlayerTeam team = scoreboard.getTeam("line" + i);
                if (team == null) team = scoreboard.createTeam("line" + i);
                int half = Math.min(16, lines[i].length());
                if (lines[i].charAt(half - 1) == '\u00a7') half--;
                team.setNamePrefix(lines[i].substring(0, half));
                team.setNameSuffix(lines[i].substring(half));
                scoreboard.addPlayerToTeam(entry, team.getRegisteredName());
                scoreboard.getValueFromObjective(entry, objective).setScorePoints(lines.length - i);
            }
            scoreboard.setObjectiveInDisplaySlot(1, objective);
        });
    }

    private void serverChat(String... lines) {
        onServer(player -> { for (String line : lines) player.addChatMessage(new ChatComponentText(line)); });
    }

    private void showsContent(String id, boolean expected) {
        check(((HudModule) PulseClient.modules().get(id)).hasContent() == expected, id + (expected ? " shows nothing" : " is shown outside its game"));
    }

    /** Plays short games against a sidebar and chat like those of the big servers. */
    private void planMinigames() {
        String name = mc.getSession().getUsername();
        step(20, () -> {
            for (Module module : PulseClient.modules().all()) module.setEnabled(module.category() == Category.MINIGAMES);
            sidebar("\u00a7e\u00a7lBED WARS", "\u00a7fMap: \u00a7aLighthouse", "\u00a7fStarting in \u00a7a10s");
        });
        step(20, () -> {
            showsContent("bedwars_overlay", false);
            sidebar("\u00a7e\u00a7lBED WARS", "\u00a7fDiamond II in \u00a7a5:23", "\u00a7cR \u00a7fRed: \u00a7a\u2713 \u00a77YOU", "\u00a79B \u00a7fBlue: \u00a7a2", "\u00a7aG \u00a7fGreen: \u00a7c\u2717");
        });
        step(10, () -> serverChat("\u00a79Bob \u00a77was killed by \u00a7c" + name + "\u00a77. \u00a7b\u00a7lFINAL KILL!", "\u00a7a" + name + " purchased \u00a76Sharpened Swords", "\u00a7aYou purchased \u00a76Wool",
                "\u00a7f\u00a7lBED DESTRUCTION > \u00a79Blue Bed \u00a77was destroyed by \u00a7c" + name + "\u00a77!"));
        step(2, () -> { for (String id : new String[] {"overlay", "generators", "upgrades", "final_kills", "stats"}) showsContent("bedwars_" + id, true); });
        shot("70-bedwars");
        step(10, () -> serverChat("\u00a76\u00a7lVICTORY!"));
        step(20, () -> sidebar("\u00a7e\u00a7lSKYWARS", "\u00a7fNext Event:", "\u00a7aRefill 1:18", "\u00a7fPlayers left: \u00a7a8"));
        step(8, () -> {
            showsContent("bedwars_overlay", false);
            showsContent("skywars_refill", true);
            mc.thePlayer.rotationYaw = 0;
            mc.thePlayer.rotationPitch = 35;
            onServer(player -> player.worldObj.setBlockState(new BlockPos(player.posX, player.posY, player.posZ + 2), Blocks.chest.getDefaultState()));
        });
        step(4, () -> ForgeEventFactory.onPlayerInteract(mc.thePlayer, PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK, mc.theWorld,
                new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ + 2), EnumFacing.UP, new Vec3(0, 0, 0)));
        shot("71-skywars-chest");
        step(20, () -> sidebar("\u00a7e\u00a7lUHC", "\u00a7fPlayers Left: \u00a7a24", "\u00a7fBorder: \u00a7a1000"));
        step(10, () -> serverChat("\u00a7eEpisode 3"));
        step(2, () -> { for (String id : new String[] {"overlay", "episodes", "border"}) showsContent("uhc_" + id, true); });
        shot("72-uhc");
        step(20, () -> sidebar("\u00a7e\u00a7lDUELS", "\u00a7fTime Left: \u00a7a4:58", "\u00a7fOpponent: \u00a7aBob", "\u00a7fMode: \u00a7aClassic Duel"));
        step(10, () -> serverChat("\u00a76\u00a7lVICTORY!"));
        step(2, () -> { showsContent("duels_winstreak", true); showsContent("duels_stats", true); });
        shot("73-duels");
        step(20, () -> {
            JsonObject stats = JsonFiles.read(PulseClient.config().root().resolve("minigame-stats.json"));
            check(stats != null && stats.getAsJsonObject("BEDWARS").get("wins").getAsInt() == 1 && stats.getAsJsonObject("BEDWARS").get("finalKills").getAsInt() == 1
                    && stats.getAsJsonObject("BEDWARS").get("bedsBroken").getAsInt() == 1, "the BedWars game was not counted correctly");
            check(stats != null && stats.getAsJsonObject("DUEL_MODES").has("Classic Duel"), "the duel mode was not counted");
            PulseMenuScreen menu = new PulseMenuScreen(null);
            mc.displayGuiScreen(menu);
            menu.show("Statistics");
        });
        shot("74-statistics");
        step(20, () -> {
            mc.displayGuiScreen(null);
            for (Module module : PulseClient.modules().all()) module.setEnabled(true);
        });
    }

    private void planCombat() {
        float[] yaw = new float[1];
        step(30, () -> {
            for (Module module : PulseClient.modules().all()) module.setEnabled(false);
            mc.thePlayer.rotationYaw = 0;
            mc.thePlayer.rotationPitch = 0;
            onServer(player -> {
                World world = player.worldObj;
                player.extinguish();
                world.setWorldTime(6000);
                for (Object entity : new ArrayList<>(world.loadedEntityList)) if (entity instanceof EntityLiving) ((Entity) entity).setDead();
                player.inventory.mainInventory[0] = new ItemStack(Items.diamond_sword);
                player.inventory.mainInventory[0].addEnchantment(Enchantment.sharpness, 1);
                player.inventory.mainInventory[1] = new ItemStack(Items.bow);
                player.inventory.mainInventory[2] = new ItemStack(Items.fishing_rod);
                player.inventory.mainInventory[4] = new ItemStack(Items.potionitem, 1, 16421);
                player.inventory.mainInventory[5] = new ItemStack(Items.potionitem, 1, 16388);
                player.inventory.mainInventory[6] = new ItemStack(Items.cooked_beef, 5);
                player.inventory.mainInventory[9] = new ItemStack(Items.arrow, 64);
                EntityPig pig = new EntityPig(world);
                pig.setPosition(player.posX, player.posY, player.posZ + 2.5);
                pig.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0);
                pig.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(200);
                pig.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
                pig.setHealth(200);
                pig.setCurrentItemOrArmor(4, new ItemStack(Items.golden_helmet));
                NBTTagCompound still = new NBTTagCompound();
                pig.writeToNBT(still);
                still.setBoolean("NoAI", true);
                pig.readFromNBT(still);
                world.spawnEntityInWorld(pig);
            });
        });
        // Several ticks can pass within one frame, and the target is only determined per frame.
        step(15, () -> {
            for (String id : new String[] {"reach_display", "combo_counter", "hit_sound", "hit_marker", "kill_effect", "hit_color", "old_animations", "net_graph", "saturation_hud", "enchantment_glint", "potion_highlight"}) {
                PulseClient.modules().get(id).setEnabled(true);
            }
            mc.thePlayer.inventory.currentItem = 0;
            mc.thePlayer.rotationYaw = 0;
            mc.thePlayer.rotationPitch = 25;
        });
        step(12, () -> {
            check(mc.objectMouseOver != null && mc.objectMouseOver.entityHit != null, "no target for the fight");
            if (mc.objectMouseOver.entityHit != null) mc.playerController.attackEntity(mc.thePlayer, mc.objectMouseOver.entityHit);
        });
        step(3, () -> {
            check(((HudModule) PulseClient.modules().get("reach_display")).hasContent(), "reach_display did not see the attack");
            if (mc.objectMouseOver.entityHit != null) mc.playerController.attackEntity(mc.thePlayer, mc.objectMouseOver.entityHit);
        });
        shot("60-hit");
        step(20, () -> check(((HudModule) PulseClient.modules().get("combo_counter")).hasContent(), "combo_counter did not count two hits"));
        step(12, () -> {
            for (String id : new String[] {"bow_charge", "projectile_trails", "rod_indicator", "damage_tint"}) PulseClient.modules().get(id).setEnabled(true);
            mc.thePlayer.inventory.currentItem = 1;
            mc.thePlayer.rotationYaw = 40;
            mc.thePlayer.rotationPitch = -10;
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), true);
            KeyBinding.onTick(mc.gameSettings.keyBindUseItem.getKeyCode());
        });
        step(1, () -> check(((HudModule) PulseClient.modules().get("bow_charge")).hasContent(), "bow_charge does not see the bow"));
        shot("61-bow");
        step(6, () -> KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), false));
        shot("62-trail");
        step(10, () -> mc.thePlayer.inventory.currentItem = 2);
        step(12, () -> {
            mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, mc.thePlayer.getHeldItem());
        });
        step(3, () -> onServer(player -> player.attackEntityFrom(DamageSource.generic, 3)));
        step(1, () -> check(((HudModule) PulseClient.modules().get("rod_indicator")).hasContent(), "rod_indicator does not see the cast"));
        shot("63-rod-tint");
        step(20, () -> {
            mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, mc.thePlayer.getHeldItem());
            mc.thePlayer.rotationYaw = 0;
            mc.thePlayer.rotationPitch = 30;
            PulseClient.modules().get("item_physics").setEnabled(true);
            onServer(player -> {
                ItemStack[] stacks = {new ItemStack(Items.diamond_sword), new ItemStack(Blocks.stone, 20), new ItemStack(Items.golden_apple)};
                for (int i = 0; i < stacks.length; i++) {
                    EntityItem item = new EntityItem(player.worldObj, player.posX - 1.5 + i * 1.5, player.posY + 1, player.posZ + 3.5, stacks[i]);
                    item.motionX = item.motionZ = 0;
                    item.setInfinitePickupDelay();
                    player.worldObj.spawnEntityInWorld(item);
                }
            });
        });
        shot("64-item-physics");
        step(5, () -> PulseClient.modules().get("flat_items").setEnabled(true));
        shot("65-flat-items");
        step(5, () -> {
            PulseClient.modules().get("freelook").setEnabled(true);
            PulseClient.modules().get("freelook").onBindPressed();
            yaw[0] = mc.thePlayer.rotationYaw;
            check(Freelook.turn(900, 0), "freelook is not active");
        });
        shot("66-freelook");
        step(3, () -> {
            check(mc.thePlayer.rotationYaw == yaw[0], "freelook turned the player");
            PulseClient.modules().get("freelook").onBindReleased();
            check(mc.gameSettings.thirdPersonView == 0 && !Freelook.turn(1, 1), "freelook did not end");
            PulseClient.modules().get("snaplook").setEnabled(true);
            PulseClient.modules().get("snaplook").onBindPressed();
            check(mc.gameSettings.thirdPersonView == 1, "snaplook does not switch");
            PulseClient.modules().get("snaplook").onBindReleased();
            check(mc.gameSettings.thirdPersonView == 0, "snaplook does not switch back");
        });
        step(10, () -> {
            Module blur = PulseClient.modules().get("motion_blur");
            blur.setEnabled(true);
            for (Setting<?> setting : blur.settings()) if (setting.id().equals("strength")) ((NumberSetting) setting).set(90.0);
            mc.thePlayer.rotationYaw = 60;
        });
        step(1, () -> mc.thePlayer.rotationYaw += 25);
        shot("67-motion-blur");
        step(10, () -> mc.displayGuiScreen(new GuiInventory(mc.thePlayer)));
        shot("68-potion-slots");
        step(20, () -> {
            mc.displayGuiScreen(null);
            for (Module module : PulseClient.modules().all()) module.setEnabled(true);
        });
    }

    private void onServer(Consumer<EntityPlayerMP> action) {
        MinecraftServer server = mc.getIntegratedServer();
        server.addScheduledTask(() -> {
            try {
                action.accept(server.getConfigurationManager().getPlayerByUUID(mc.thePlayer.getUniqueID()));
            } catch (RuntimeException e) {
                failures.add("server task: " + e);
            }
        });
    }

    /** Gives armour, items and effects, so that HUD elements have live data. */
    private void equipPlayer() {
        MinecraftServer server = mc.getIntegratedServer();
        server.addScheduledTask(() -> {
            // Monsters have killed the test player before.
            server.setDifficultyForAllWorlds(EnumDifficulty.PEACEFUL);
            EntityPlayerMP player = server.getConfigurationManager().getPlayerByUUID(mc.thePlayer.getUniqueID());
            Item[] armor = {Items.diamond_boots, Items.iron_leggings, Items.diamond_chestplate, Items.golden_helmet};
            for (int i = 0; i < armor.length; i++) player.inventory.armorInventory[i] = new ItemStack(armor[i], 1, 20 + i * 10);
            player.inventory.mainInventory[0] = new ItemStack(Items.diamond_sword, 1, 400);
            player.inventory.mainInventory[1] = new ItemStack(Items.bow);
            player.inventory.mainInventory[12] = new ItemStack(Items.arrow, 47);
            player.inventory.mainInventory[20] = new ItemStack(Items.golden_apple, 6);
            player.inventory.mainInventory[25] = new ItemStack(Items.ender_pearl, 16);
            Scoreboard scoreboard = server.worldServers[0].getScoreboard();
            ScoreObjective objective = scoreboard.addScoreObjective("smoke", IScoreObjectiveCriteria.DUMMY);
            objective.setDisplayName("\u00a7e\u00a7lBED WARS");
            String[] lines = {"\u00a7ewww.example.net", "\u00a7fKills: \u00a7a4", "\u00a7fMap: \u00a7aLighthouse", "\u00a77" + mc.getSession().getUsername()};
            for (int i = 0; i < lines.length; i++) scoreboard.getValueFromObjective(lines[i], objective).setScorePoints(i + 1);
            scoreboard.setObjectiveInDisplaySlot(1, objective);
            player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 6000, 1));
            player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 2400, 0));
        });
    }

    private void check(boolean ok, String message) { if (!ok) failures.add(message); }

    private void finish() {
        String result = failures.isEmpty() ? "PASS " + PulseClient.modules().all().size() + " modules" : "FAIL\n" + String.join("\n", failures);
        try {
            Files.write(new File(mc.mcDataDir, "smoke-performance.txt").toPath(), performance.toString().getBytes(StandardCharsets.UTF_8));
            Files.write(new File(mc.mcDataDir, "smoke-result.txt").toPath(), result.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("PULSE SMOKE: " + result);
        mc.shutdown();
    }
}

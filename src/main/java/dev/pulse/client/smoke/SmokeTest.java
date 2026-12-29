package dev.pulse.client.smoke;

import com.google.gson.JsonObject;
import dev.pulse.client.PulseClient;
import dev.pulse.client.config.JsonFiles;
import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.modules.gameplay.InventorySort;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.screen.HudEditorScreen;
import dev.pulse.client.ui.screen.MainMenuScreen;
import dev.pulse.client.ui.screen.PulseMenuScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;

/**
 * Drives the real client when started with -Dpulse.smoke=true: opens every screen, joins a flat world, cycles every
 * module, checks persistence, takes screenshots, and writes smoke-result.txt. Never active for players.
 */
public final class SmokeTest {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final Deque<Runnable> steps = new ArrayDeque<>();
    private final List<String> failures = Collections.synchronizedList(new ArrayList<>());
    private final List<Module> initiallyOn = new ArrayList<>();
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
        int index = 0;
        for (MenuPage page : PulseClient.pages()) {
            step(12, () -> mc.displayGuiScreen(new PulseMenuScreen(null, page)));
            shot("page-" + index++ + "-" + page.title().toLowerCase().replace(' ', '-'));
        }
        step(0, () -> mc.launchIntegratedServer("smoke", "smoke", new WorldSettings(1, WorldSettings.GameType.SURVIVAL, false, false, WorldType.FLAT)));
        steps.add(this::awaitWorld);
    }

    private void awaitWorld() {
        if (mc.thePlayer == null || mc.currentScreen != null && !(mc.currentScreen instanceof net.minecraft.client.gui.GuiIngameMenu)) {
            steps.addFirst(this::awaitWorld);
            return;
        }
        mc.gameSettings.pauseOnLostFocus = false;
        mc.displayGuiScreen(null);
        equipPlayer();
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
        planVisuals();
        planInventory();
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
            Files.write(new File(mc.mcDataDir, "smoke-result.txt").toPath(), result.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("PULSE SMOKE: " + result);
        mc.shutdown();
    }
}

package dev.pulse.client.smoke;

import dev.pulse.client.modules.extra.JumpCounter;
import dev.pulse.client.modules.chat.ChatCalculator;
import dev.pulse.client.modules.hosting.ServerHost;
import com.google.gson.JsonObject;
import dev.pulse.client.PulseClient;
import dev.pulse.client.config.JsonFiles;
import dev.pulse.client.event.EventBus;
import dev.pulse.client.event.ScreenEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.hud.HudModule;
import dev.pulse.client.mixin.chat.ChatComponentAccessor;
import dev.pulse.client.mixin.gameplay.PauseScreenAccessor;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.modules.chat.ChatTabs;
import dev.pulse.client.modules.gameplay.AutoReconnect;
import dev.pulse.client.modules.gameplay.InventorySort;
import dev.pulse.client.modules.gameplay.PackProfiles;
import dev.pulse.client.modules.screen.InventorySearch;
import dev.pulse.client.modules.social.SocialModules;
import dev.pulse.client.modules.visual.Freelook;
import dev.pulse.client.service.Stacks;
import dev.pulse.client.service.Texts;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.TextSetting;
import dev.pulse.client.setting.NumberSetting;
import dev.pulse.client.setting.Setting;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.screen.HudEditorScreen;
import dev.pulse.client.ui.screen.MainMenuScreen;
import dev.pulse.client.ui.screen.PulseMenuScreen;
import net.minecraft.client.CameraType;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Drives the real client through its features and writes smoke-result.txt. Active only with -Dpulse.smoke=<part>. */
public final class SmokeTest {
    private static final int PATIENCE_TICKS = 20 * 60;

    private record Step(int delay, BooleanSupplier ready, Runnable action) { }

    private final Minecraft mc = Minecraft.getInstance();
    private final Deque<Step> steps = new ArrayDeque<>();
    private final List<String> failures = Collections.synchronizedList(new ArrayList<>());
    private int waited;
    private boolean done;
    private final List<Long> frameTimes = new ArrayList<>();
    private final StringBuilder performance = new StringBuilder();
    private boolean measuring;
    private long lastFrame;

    /** Which part to run: hud, world, fight or speed. Parts are independent, so several can run at the same time. */
    private final String part = System.getProperty("pulse.smoke");

    public SmokeTest() {
        when(() -> mc.getOverlay() == null && mc.screen != null, () -> {
            check(mc.screen instanceof MainMenuScreen, "main menu was not replaced: " + mc.screen);
            mc.options.pauseOnLostFocus = false;
        });
        if (part.equals("hud")) planMenus();
        step(5, SmokeGame::createWorld);
        when(() -> mc.level != null && mc.player != null && mc.screen == null && mc.getOverlay() == null, () -> { });
        switch (part) {
            case "hud" -> planHud();
            case "world" -> {
                planVisuals();
                planScene();
                planExtras();
                planTrack();
                planMore();
                planDisplays();
                planFeatures();
            }
            case "fight" -> {
                planCombat();
                planMinigames();
                planInventory();
            }
            case "speed" -> planSpeed();
            case "host" -> {
                planCosmetics();
                planHost();
            }
            default -> failures.add("There is no part " + part);
        }
        step(5, this::finish);
    }

    private void planMenus() {
        shot("01-main-menu");
        // Pages of modules that are off do not exist, so everything is on for a moment.
        List<Module> wereOff = new ArrayList<>();
        step(1, () -> {
            for (Module module : PulseClient.modules().all()) if (!module.isEnabled()) wereOff.add(module);
            all(true);
        });
        step(2, () -> {
            PulseClient.settings().accent.palette.set("Emerald");
            mc.setScreen(new PulseMenuScreen(null));
        });
        shot("02-accent-mods");
        step(2, () -> mc.setScreen(settings("Interface")));
        shot("03-accent-settings");
        step(2, () -> mc.setScreen(new MainMenuScreen()));
        shot("04-accent-main-menu");
        step(2, () -> PulseClient.settings().accent.palette.reset());
        int index = 0;
        for (MenuPage page : PulseClient.pages()) {
            step(4, () -> {
                check(page.isAvailable(), "the page " + page.title() + " is missing although its module is on");
                mc.setScreen(new PulseMenuScreen(null, page));
            });
            shot("page-" + index++ + "-" + page.title().toLowerCase(Locale.ROOT).replace(' ', '-'));
        }
        step(1, () -> {
            for (Module module : wereOff) module.setEnabled(false);
        });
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

    private void planHud() {
        List<Module> initiallyOn = new ArrayList<>();
        step(5, () -> {
            equipPlayer();
            for (Module module : PulseClient.modules().all()) if (module.isEnabled()) initiallyOn.add(module);
        });
        step(20, () -> { });
        shot("10-hud-defaults");
        for (Module module : PulseClient.modules().all()) {
            step(0, () -> {
                boolean before = module.isEnabled();
                module.toggle();
                check(module.isEnabled() != before, module.id() + " did not toggle");
            });
            step(0, () -> {
                check(module.isEnabled() != initiallyOn.contains(module), module.id() + " was switched off while running");
                module.setEnabled(initiallyOn.contains(module));
            });
        }
        step(5, () -> { for (Module module : PulseClient.modules().all()) module.setEnabled(module.enabledByDefault() || module instanceof HudModule); });
        step(20, () -> { });
        shot("11-hud-all");
        step(5, () -> mc.setScreen(new HudEditorScreen(null)));
        shot("12-hud-editor");
        step(1, this::checkDefaultPositions);
        step(5, () -> mc.setScreen(new PulseMenuScreen(null)));
        shot("13-menu-in-game");
        step(5, () -> {
            mc.setScreen(null);
            all(true);
            // This one would keep the messages out of the picture.
            PulseClient.modules().get("stream_mode").setEnabled(false);
        });
        step(6, () -> {
            say("\u00a7a[VIP] Steve\u00a7f: trading 3 diamonds, meet me at 192.168.0.12");
            say("\u00a7eThe game starts in \u00a7c5\u00a7e seconds!");
            say(mc.getUser().getName() + " whispers to you: hello");
            mc.setScreen(new ChatScreen("", false));
        });
        shot("14-chat");
        step(5, () -> {
            mc.setScreen(null);
            all(true);
        });
        step(20, () -> {
            for (Module module : PulseClient.modules().all()) check(module.isEnabled(), module.id() + " did not stay enabled");
            PulseClient.config().saveNow();
        });
        step(2, () -> {
            JsonObject saved = JsonFiles.read(PulseClient.config().root().resolve("profiles/Default.json"));
            check(saved != null, "profile was not saved");
            if (saved == null) return;
            for (Module module : PulseClient.modules().all()) {
                JsonObject stored = saved.getAsJsonObject("modules").getAsJsonObject(module.id());
                check(stored != null && stored.get("enabled").getAsBoolean(), module.id() + " state was not saved");
            }
            PulseClient.config().resetActiveProfile();
            PulseClient.config().load();
            for (Module module : PulseClient.modules().all()) check(module.isEnabled(), module.id() + " was not restored");
        });
    }

    /** The same dark, rainy scene without and with the visual modules. */
    private void planVisuals() {
        step(60, () -> {
            all(false);
            select(2);
            onServer(player -> {
                SmokeGame.time(player, 18000);
                SmokeGame.rain(player, true);
                player.getInventory().setItem(2, new ItemStack(Items.TORCH));
                look(player, 0, 15);
                for (int i = 0; i < 3; i++) pig(player, -2 + i * 2, 5);
            });
        });
        shot("20-visual-off");
        step(30, () -> only("hitboxes", "crosshair", "dynamic_lights"));
        shot("21-dynamic-light-hitboxes");
        step(40, () -> only("fullbright", "weather_visuals"));
        shot("22-fullbright");
        int[] night = new int[1];
        int[] bright = new int[1];
        step(2, () -> brightness(bright));
        step(20, () -> only("weather_visuals"));
        step(20, () -> brightness(night));
        step(2, () -> check(bright[0] > night[0] + 30, "fullbright changes the brightness from " + night[0] + " to " + bright[0]));
        step(30, () -> { for (Module module : PulseClient.modules().all()) module.setEnabled(module.category() == Category.VISUAL); });
        shot("23-visual-on");
        step(20, () -> {
            only("zoom");
            PulseClient.modules().get("zoom").onBindPressed();
        });
        shot("24-zoom");
        step(5, () -> PulseClient.modules().get("zoom").onBindReleased());
    }

    private void planTrack() {
        String[] track = {"play_time", "distance_travelled", "death_counter", "cps_graph", "speed_graph", "spawn_compass", "portal_coordinates", "enchantment_display", "countdown"};
        step(30, () -> {
            only(track);
            PulseClient.modules().get("countdown").onBindPressed();
            mc.options.keyUp.setDown( true);
        });
        step(5, () -> mc.options.keyUp.setDown( false));
        step(5, () -> {
            for (String id : track) check(((HudModule) PulseClient.modules().get(id)).hasContent() || id.equals("enchantment_display"), id + " shows nothing");
        });
        shot("94-track");
        step(5, () -> mc.setScreen(new HudEditorScreen(null)));
        shot("94-track-editor");
        step(5, () -> mc.setScreen(null));
    }

    private void planDisplays() {
        String[] displays = {"notes", "sleep_timer", "daylight_bar", "height_meter", "jump_counter", "hit_accuracy", "health_log", "game_info"};
        step(10, () -> {
            only(displays);
            PulseClient.modules().get("air_timer").setEnabled(true);
            ((TextSetting) setting("notes", "line1")).set("Bring torches");
        });
        step(3, () -> mc.options.keyJump.setDown( true));
        step(12, () -> mc.options.keyJump.setDown( false));
        step(10, () -> onServer(player -> player.setHealth(15)));
        step(5, () -> {
            for (String id : displays) check(((HudModule) PulseClient.modules().get(id)).hasContent(), id + " shows nothing");
            check(!((HudModule) PulseClient.modules().get("air_timer")).hasContent(), "air_timer shows on land");
            check(((JumpCounter) PulseClient.modules().get("jump_counter")).jumps() == 1, "jump_counter counted " + ((JumpCounter) PulseClient.modules().get("jump_counter")).jumps());
        });
        shot("89-displays");
        step(5, () -> mc.setScreen(new HudEditorScreen(null)));
        shot("89-displays-editor");
        step(5, () -> mc.setScreen(null));
        step(5, () -> onServer(player -> player.setHealth(player.getMaxHealth())));
    }

    /** The modules of 1.6: messages, guides for building, effects and alerts. */
    private void planMore() {
        step(8, () -> {
            only("whisper_alert", "hide_join_messages", "chat_emotes");
            mc.gui.getChat().clearMessages(true);
            chat("Alex joined the game");
            chat("Alex whispers to you: hello");
            mc.setScreen(new ChatScreen("I :heart: Pulse :star: :shrug:", false));
        });
        shot("85-messages");
        step(5, () -> {
            check(((ChatComponentAccessor) mc.gui.getChat()).pulse$drawn().size() == 1, "hide_join_messages leaves " + ((ChatComponentAccessor) mc.gui.getChat()).pulse$drawn().size() + " lines");
            check(typed().startsWith("I \u2764 Pulse \u2605"), "chat_emotes wrote " + typed());
            mc.setScreen(null);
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
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            ((NumberSetting) setting("landing_ring", "minimum")).set(0.5);
            mc.options.keyUp.setDown( true);
            mc.options.keyJump.setDown( true);
        });
        step(9, () -> mc.options.keyJump.setDown( false));
        shot("86-trail");
        step(5, () -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            only("speed_lines", "color_filter", "hotbar_style", "watermark", "ambient_particles", "level_effect");
            ((NumberSetting) setting("speed_lines", "from")).set(3.0);
        });
        step(8, () -> onServer(player -> player.giveExperienceLevels(1)));
        shot("87-effects");
        step(5, () -> {
            mc.options.keyUp.setDown( false);
            only("inventory_full_alert", "low_stack_alert", "night_alert");
            onServer(player -> {
                SmokeGame.time(player, 12530);
                for (int i = 0; i < 36; i++) player.getInventory().setItem(i, new ItemStack(Items.COBBLESTONE, 64));
                player.getInventory().setItem(player.getInventory().getSelectedSlot(), new ItemStack(Items.TORCH, 9));
            });
        });
        step(15, () -> onServer(player -> player.getInventory().setItem(player.getInventory().getSelectedSlot(), new ItemStack(Items.TORCH, 8))));
        shot("88-alerts");
        step(5, () -> onServer(player -> {
            player.getInventory().clearContent();
            SmokeGame.time(player, 6000);
        }));
    }

    private String typed() {
        for (GuiEventListener child : mc.screen.children()) if (child instanceof EditBox input) return input.getValue();
        return "";
    }

    /** The modules of 1.5: chat, markings in the world, particles and picture overlays. */
    private void planExtras() {
        List<Component> history = new ArrayList<>();
        step(5, () -> {
            only("compact_chat", "chat_mentions", "chat_word_filter", "chat_calculator");
            ((TextSetting) setting("chat_word_filter", "words")).set("cheap gold");
            mc.gui.getChat().clearMessages(true);
            for (int i = 0; i < 3; i++) chat("<Alex> the same again");
            chat("<Alex> hello " + Texts.ownName());
            chat("<Bob> cheap gold at my shop");
            mc.setScreen(new ChatScreen("=3s+12", false));
        });
        shot("90-chat");
        step(5, () -> {
            for (GuiMessage line : ((ChatComponentAccessor) mc.gui.getChat()).pulse$history()) history.add(line.content());
            check(history.size() == 3, "compact_chat keeps " + history.size() + " messages instead of 3");
            check(((ChatComponentAccessor) mc.gui.getChat()).pulse$drawn().size() == 2, "the chat draws " + ((ChatComponentAccessor) mc.gui.getChat()).pulse$drawn().size() + " lines instead of 2");
            check(((ChatCalculator) PulseClient.modules().get("chat_calculator")).result().equals("= 204"), "chat_calculator shows nothing");
            mc.setScreen(null);
            only("breadcrumbs", "ruler", "light_overlay", "item_labels", "copy_coordinates");
            ((NumberSetting) setting("light_overlay", "radius")).set(12.0);
            onServer(player -> {
                clear(player);
                SmokeGame.time(player, 18000);
                look(player, 0, 35);
                player.getInventory().setItem(0, Stacks.worn(Items.DIAMOND_SWORD, 0.4f));
                player.getInventory().setItem(1, Stacks.worn(Items.IRON_PICKAXE, 0.9f));
                player.getInventory().setItem(10, new ItemStack(Items.GOLDEN_APPLE));
                player.getInventory().setItem(11, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE));
                ItemEntity apples = new ItemEntity(player.level(), player.getX() + 1, player.getY(), player.getZ() + 5, new ItemStack(Items.GOLDEN_APPLE, 3));
                apples.setPickUpDelay(2000);
                player.level().addFreshEntity(apples);
            });
        });
        step(10, () -> {
            PulseClient.modules().get("ruler").onBindPressed();
            PulseClient.modules().get("copy_coordinates").onBindPressed();
            check(mc.keyboardHandler.getClipboard().matches("-?\\d+ -?\\d+ -?\\d+"), "copy_coordinates copied " + mc.keyboardHandler.getClipboard());
            mc.options.keyUp.setDown( true);
        });
        step(20, () -> {
            mc.options.keyUp.setDown( false);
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
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        });
        shot("92-overlays");
        step(10, () -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            only("rarity_colors", "durability_numbers");
            mc.setScreen(new InventoryScreen(mc.player));
        });
        shot("93-slots");
        step(5, () -> mc.setScreen(null));
    }

    private void chat(String text) { mc.gui.getChat().addMessage(Component.literal(text)); }

    /** World, appearance and inventory modules. */
    private void planScene() {
        step(30, () -> {
            only("block_outline", "hand_position", "time_changer", "sky_color", "tnt_timer", "chunk_borders", "item_size", "beacon_beams", "hit_particles", "server_tps",
                    "paper_doll", "inventory_hud", "block_counter", "pickup_log", "vanilla_hud");
            sidebar("Scene", "test");
            ((NumberSetting) setting("time_changer", "hour")).set(19.0);
            select(7);
            onServer(player -> {
                clear(player);
                SmokeGame.rain(player, false);
                player.getInventory().setItem(7, new ItemStack(SmokeGame.PURPLE_WOOL, 12));
                look(player, 0, 30);
                player.level().setBlockAndUpdate(player.blockPosition().offset(0, 0, 2), Blocks.GOLD_BLOCK.defaultBlockState());
                ItemEntity diamonds = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), new ItemStack(Items.DIAMOND, 3));
                diamonds.setPickUpDelay(10);
                PrimedTnt tnt = new PrimedTnt(player.level(), player.getX() - 2, player.getY(), player.getZ() + 4, player);
                tnt.setFuse(90);
                player.level().addFreshEntity(tnt);
                player.level().addFreshEntity(diamonds);
            });
        });
        step(25, () -> check(((HudModule) PulseClient.modules().get("pickup_log")).hasContent(), "pickup_log did not notice the diamonds"));
        step(0, this::checkPlaces);
        shot("80-scene");
        step(5, () -> onServer(SmokeTest::clear));
        step(20, () -> {
            check(((HudModule) PulseClient.modules().get("server_tps")).hasContent(), "server_tps has no data");
            float sun = mc.gameRenderer.getMainCamera().attributeProbe().getValue(EnvironmentAttributes.SUN_ANGLE, 1);
            check(sun > 60 && sun < 120, "time_changer does not change the sky: " + sun);
            only("cape", "halo", "own_nametag", "nametag_style", "entity_shadows", "fov_effects", "view_bobbing", "armor_alert");
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            turn(0, 10);
        });
        shot("81-cape");
        step(20, () -> {
            only("day_counter", "light_level", "chunk_info", "rotation", "server_address", "player_count", "inventory_space", "health_display", "protection_display", "xp_info", "real_time", "target_block", "weather_info");
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            turn(0, 30);
        });
        step(0, this::checkPlaces);
        shot("84-information");
        step(20, () -> {
            only("hide_armor", "stuck_arrows", "halo", "own_nametag", "entity_distance");
            ((ModeSetting) setting("halo", "style")).set("Hat");
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        });
        shot("82-hat-no-armor");
        step(12, () -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            only("drop_protection");
            select(0);
            onServer(player -> {
                player.getInventory().setItem(0, new ItemStack(Items.DIAMOND_SWORD));
                player.getInventory().setItem(6, new ItemStack(Items.COOKED_BEEF, 5));
            });
        });
        step(12, () -> SmokeGame.drop());
        step(12, () -> {
            check(!mc.player.getMainHandItem().isEmpty(), "drop_protection let the sword go");
            SmokeGame.drop();
            SmokeGame.drop();
        });
        step(5, () -> {
            check(mc.player.getMainHandItem().isEmpty(), "drop_protection blocks the second press");
            only("menu_background", "inventory_search", "item_details", "food_tooltip", "sound_filter", "health_alert", "effect_alert", "disconnect_confirm");
            mc.setScreen(new InventoryScreen(mc.player));
        });
        step(5, () -> {
            List<String> tooltip = Stacks.slot(6).getTooltipLines(Item.TooltipContext.of(mc.level), mc.player, TooltipFlag.NORMAL).stream().map(Component::getString).toList();
            check(tooltip.toString().contains("Saturation +12.8"), "food_tooltip is missing: " + tooltip);
            InventorySearch.open(mc.screen, "wool");
        });
        shot("83-search");
        step(5, () -> mc.setScreen(new PauseScreen(true)));
        step(5, () -> {
            Button leave = ((PauseScreenAccessor) mc.screen).pulse$disconnect();
            int x = leave.getX() + 5;
            check(EventBus.INSTANCE.post(new ScreenEvent.Click(mc.screen, 0, true, x, leave.getY() + 5)).isCanceled() == (((BooleanSetting) setting("disconnect_confirm", "singleplayer")).on()), "disconnect_confirm did not ask");
            mc.setScreen(null);
        });
    }

    /** Uses the remaining modules the way a player would and checks the effect. */
    private void planFeatures() {
        step(20, () -> {
            only();
            select(0);
            onServer(player -> {
                player.getInventory().setItem(3, new ItemStack(Items.DIAMOND_SHOVEL));
                look(player, 0, 90);
            });
        });
        step(8, () -> {
            PulseClient.modules().get("auto_tool").setEnabled(true);
            mc.options.keyAttack.setDown(true);
        });
        step(5, () -> {
            check(Stacks.selected() == 3, "auto_tool did not select the shovel");
            mc.options.keyAttack.setDown(false);
        });
        step(5, () -> {
            check(Stacks.selected() == 0, "auto_tool did not switch back");
            turn(0, 0);
            PulseClient.modules().get("toggle_sprint").setEnabled(true);
        });
        step(2, () -> {
            check(mc.options.keySprint.isDown(), "toggle_sprint does not hold the key");
            PulseClient.modules().get("toggle_sprint").setEnabled(false);
            check(!mc.options.keySprint.isDown(), "toggle_sprint did not release the key");
        });
        step(2, () -> {
            String name = mc.getUser().getName();
            int alias = mc.font.width("You");
            check(mc.font.width(name) != alias, "name is masked without stream_mode");
            PulseClient.modules().get("stream_mode").setEnabled(true);
            check(mc.font.width(name) == alias, "stream_mode does not mask the name");
            check(mc.font.width(Component.literal(name)) == alias, "stream_mode does not mask components");
            PulseClient.modules().get("stream_mode").setEnabled(false);
        });
        step(2, () -> {
            mc.gui.getChat().clearMessages(false);
            say("<Steve> hello");
            say("Alex joined the game");
            ChatComponentAccessor chat = (ChatComponentAccessor) mc.gui.getChat();
            ChatTabs tabs = PulseClient.modules().get(ChatTabs.class);
            tabs.setEnabled(true);
            tabs.select(1);
            check(chat.pulse$drawn().size() == 1 && chat.pulse$history().size() == 2, "chat_tabs does not filter");
            tabs.setEnabled(false);
            check(chat.pulse$drawn().size() == 2, "chat_tabs did not restore the chat");
            PulseClient.modules().get("chat_timestamps").setEnabled(true);
            StringBuilder line = new StringBuilder();
            chat.pulse$drawn().get(0).content().accept((index, style, codePoint) -> {
                line.appendCodePoint(codePoint);
                return true;
            });
            check(line.toString().contains("["), "chat_timestamps shows no time: " + line);
        });
        step(5, () -> {
            PackProfiles packs = PulseClient.modules().get(PackProfiles.class);
            packs.put("Smoke");
            packs.apply("Smoke");
        });
        when(() -> mc.getOverlay() == null, () -> { });
        step(20, () -> {
            only("tab_list", "bars", "low_fire", "pumpkin_overlay", "scoreboard_style", "waypoints", "auto_reconnect");
            SocialModules.friends().put(mc.getUser().getName(), "", "", false);
            mc.gui.setOverlayMessage(Component.literal("Action bar message"), false);
            mc.options.keyPlayerList.setDown(true);
            sidebar("\u00a7e\u00a7lBED WARS", "\u00a77" + mc.getUser().getName(), "\u00a7fMap: \u00a7aLighthouse", "\u00a7fKills: \u00a7a4", "\u00a7ewww.example.net");
            onServer(player -> {
                ServerBossEvent boss = SmokeGame.dragonBar();
                boss.setProgress(0.6f);
                boss.addPlayer(player);
                player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CARVED_PUMPKIN));
                player.setGameMode(GameType.SURVIVAL);
                player.igniteForSeconds(4);
            });
        });
        shot("50-overlays");
        step(3, () -> {
            mc.options.keyPlayerList.setDown(false);
            ((AutoReconnect) PulseClient.modules().get("auto_reconnect")).remember(new ServerData("Test", "127.0.0.1:1", ServerData.Type.OTHER));
        });
        step(5, () -> mc.setScreen(new DisconnectedScreen(new TitleScreen(), Component.translatable("disconnect.lost"), Component.literal("Timed out"))));
        shot("51-reconnect");
        step(5, () -> mc.setScreen(new DisconnectedScreen(new TitleScreen(), Component.translatable("disconnect.lost"), Component.literal("You are banned from this server"))));
        shot("52-banned");
        step(5, () -> mc.setScreen(null));
        step(5, () -> onServer(player -> player.kill(player.level())));
        when(() -> mc.player.isDeadOrDying(), () -> { });
        step(20, () -> {
            JsonObject waypoints = JsonFiles.read(PulseClient.config().root().resolve("waypoints.json"));
            check(waypoints != null && waypoints.toString().contains("Last death"), "waypoints did not mark the death");
            mc.player.respawn();
        });
        when(() -> !mc.player.isDeadOrDying(), () -> mc.setScreen(null));
    }

    /** A real fight, then the camera and item effects. */
    private void planCombat() {
        float[] yaw = new float[1];
        int[] before = new int[1];
        int[] after = new int[1];
        step(30, () -> {
            only();
            select(0);
            onServer(player -> {
                clear(player);
                SmokeGame.time(player, 6000);
                Inventory items = player.getInventory();
                ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
                sword.enchant(player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 1);
                items.setItem(0, sword);
                items.setItem(1, new ItemStack(Items.BOW));
                items.setItem(2, new ItemStack(Items.FISHING_ROD));
                items.setItem(4, PotionContents.createItemStack(Items.SPLASH_POTION, Potions.HEALING));
                items.setItem(5, PotionContents.createItemStack(Items.SPLASH_POTION, Potions.POISON));
                items.setItem(6, new ItemStack(Items.COOKED_BEEF, 5));
                items.setItem(9, new ItemStack(Items.ARROW, 64));
                look(player, 0, 25);
                Pig pig = pig(player, 0, 2.5);
                pig.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
                pig.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
                pig.setHealth(200);
            });
        });
        // Several ticks can pass within one frame, and the target is only determined per frame.
        step(15, () -> only("reach_display", "combo_counter", "hit_sound", "hit_marker", "kill_effect", "hit_color", "old_animations", "net_graph", "saturation_hud", "enchantment_glint", "potion_highlight"));
        step(12, this::hit);
        // Longer than the target is immune, even if the server lags behind a little.
        step(20, () -> {
            check(((HudModule) PulseClient.modules().get("reach_display")).hasContent(), "reach_display did not see the attack");
            hit();
        });
        shotSoon("60-hit");
        when(() -> ((HudModule) PulseClient.modules().get("combo_counter")).hasContent(), () -> { });
        step(8, () -> {
            for (String id : new String[] {"bow_charge", "projectile_trails", "rod_indicator", "damage_tint"}) PulseClient.modules().get(id).setEnabled(true);
            select(1);
            turn(40, -10);
            mc.options.keyUse.setDown(true);
        });
        step(14, () -> check(((HudModule) PulseClient.modules().get("bow_charge")).hasContent(), "bow_charge does not see the bow"));
        shotSoon("61-bow");
        step(2, () -> mc.options.keyUse.setDown(false));
        step(4, () -> { });
        shotSoon("62-trail");
        step(10, () -> select(2));
        step(12, () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND));
        step(6, () -> onServer(player -> player.hurtServer(player.level(), player.damageSources().generic(), 3)));
        step(4, () -> check(((HudModule) PulseClient.modules().get("rod_indicator")).hasContent(), "rod_indicator does not see the cast"));
        shotSoon("63-rod-tint");
        step(30, () -> {
            mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            only("item_physics");
            onServer(player -> {
                look(player, 0, 30);
                ItemStack[] stacks = {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.STONE, 20), new ItemStack(Items.GOLDEN_APPLE)};
                for (int i = 0; i < stacks.length; i++) {
                    ItemEntity item = new ItemEntity(player.level(), player.getX() - 1.5 + i * 1.5, player.getY() + 1, player.getZ() + 3.5, stacks[i], 0, 0, 0);
                    item.setNeverPickUp();
                    player.level().addFreshEntity(item);
                }
            });
        });
        step(20, () -> { });
        shot("64-item-physics");
        step(5, () -> only("flat_items"));
        shot("65-flat-items");
        step(5, () -> {
            only("freelook");
            PulseClient.modules().get("freelook").onBindPressed();
            yaw[0] = mc.player.getYRot();
            check(Freelook.turn(900, 0), "freelook is not active");
        });
        shot("66-freelook");
        step(3, () -> {
            check(mc.player.getYRot() == yaw[0], "freelook turned the player");
            check(Math.abs(mc.gameRenderer.getMainCamera().yRot() - yaw[0]) > 90, "freelook did not turn the camera");
            PulseClient.modules().get("freelook").onBindReleased();
            check(mc.options.getCameraType().isFirstPerson() && !Freelook.turn(1, 1), "freelook did not end");
            PulseClient.modules().get("snaplook").setEnabled(true);
            PulseClient.modules().get("snaplook").onBindPressed();
            check(mc.options.getCameraType() == CameraType.THIRD_PERSON_BACK, "snaplook does not switch");
            PulseClient.modules().get("snaplook").onBindReleased();
            check(mc.options.getCameraType().isFirstPerson(), "snaplook does not switch back");
        });
        step(10, () -> {
            only();
            turn(60, 30);
        });
        step(5, () -> brightness(before));
        step(10, () -> {
            only("motion_blur");
            ((NumberSetting) setting("motion_blur", "strength")).set(90.0);
        });
        step(20, () -> brightness(after));
        step(2, () -> check(Math.abs(before[0] - after[0]) < 12, "motion_blur changes the brightness from " + before[0] + " to " + after[0]));
        step(10, () -> turn(85, 30));
        shotSoon("67-motion-blur");
        step(5, () -> {
            only("potion_highlight");
            mc.setScreen(new InventoryScreen(mc.player));
        });
        shot("68-potion-slots");
        step(5, () -> mc.setScreen(null));
    }

    /** Of the ground, away from everything that moves. */
    private void brightness(int[] result) {
        Screenshot.takeScreenshot(mc.getMainRenderTarget(), image -> {
            try (image) {
                result[0] = image.getPixel(60, 300) >> 8 & 255;
            }
        });
    }

    private void hit() {
        check(mc.hitResult instanceof EntityHitResult, "no target for the fight");
        if (!(mc.hitResult instanceof EntityHitResult target)) return;
        mc.gameMode.attack(mc.player, target.getEntity());
        SmokeGame.swing();
    }

    /** Plays short games against a sidebar and chat like those of the big servers. */
    private void planMinigames() {
        String name = mc.getUser().getName();
        BlockPos[] chest = new BlockPos[1];
        step(20, () -> {
            for (Module module : PulseClient.modules().all()) module.setEnabled(module.category() == Category.MINIGAMES);
            sidebar("\u00a7e\u00a7lBED WARS", "\u00a7fMap: \u00a7aLighthouse", "\u00a7fStarting in \u00a7a10s");
        });
        step(20, () -> {
            showsContent("bedwars_overlay", false);
            sidebar("\u00a7e\u00a7lBED WARS", "\u00a7fDiamond II in \u00a7a5:23", "\u00a7cR \u00a7fRed: \u00a7a\u2713 \u00a77YOU", "\u00a79B \u00a7fBlue: \u00a7a2", "\u00a7aG \u00a7fGreen: \u00a7c\u2717");
        });
        step(20, () -> serverChat("\u00a79Bob \u00a77was killed by \u00a7c" + name + "\u00a77. \u00a7b\u00a7lFINAL KILL!", "\u00a7a" + name + " purchased \u00a76Sharpened Swords", "\u00a7aYou purchased \u00a76Wool",
                "\u00a7f\u00a7lBED DESTRUCTION > \u00a79Blue Bed \u00a77was destroyed by \u00a7c" + name + "\u00a77!"));
        step(10, () -> { for (String id : new String[] {"overlay", "generators", "upgrades", "final_kills", "stats"}) showsContent("bedwars_" + id, true); });
        shot("70-bedwars");
        step(10, () -> serverChat("\u00a76\u00a7lVICTORY!"));
        step(20, () -> sidebar("\u00a7e\u00a7lSKYWARS", "\u00a7fNext Event:", "\u00a7aRefill 1:18", "\u00a7fPlayers left: \u00a7a8"));
        step(20, () -> {
            showsContent("bedwars_overlay", false);
            showsContent("skywars_refill", true);
            onServer(player -> {
                look(player, 0, 35);
                player.level().setBlockAndUpdate(player.blockPosition().offset(0, 0, 2), Blocks.CHEST.defaultBlockState());
            });
        });
        step(10, () -> {
            chest[0] = mc.player.blockPosition().offset(0, 0, 2);
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(chest[0]), Direction.UP, chest[0], false));
        });
        when(() -> mc.screen != null, () -> mc.player.closeContainer());
        shot("71-skywars-chest");
        step(20, () -> sidebar("\u00a7e\u00a7lUHC", "\u00a7fPlayers Left: \u00a7a24", "\u00a7fBorder: \u00a7a1000"));
        step(20, () -> serverChat("\u00a7eEpisode 3"));
        step(10, () -> { for (String id : new String[] {"overlay", "episodes", "border"}) showsContent("uhc_" + id, true); });
        shot("72-uhc");
        step(20, () -> sidebar("\u00a7e\u00a7lDUELS", "\u00a7fTime Left: \u00a7a4:58", "\u00a7fOpponent: \u00a7aBob", "\u00a7fMode: \u00a7aClassic Duel"));
        step(20, () -> serverChat("\u00a76\u00a7lVICTORY!"));
        step(10, () -> {
            showsContent("duels_winstreak", true);
            showsContent("duels_stats", true);
        });
        shot("73-duels");
        step(20, () -> {
            JsonObject stats = JsonFiles.read(PulseClient.config().root().resolve("minigame-stats.json"));
            check(stats != null, "no statistics were saved");
            if (stats == null) return;
            JsonObject bedwars = stats.getAsJsonObject("BEDWARS");
            check(bedwars != null && bedwars.get("wins").getAsInt() == 1 && bedwars.get("finalKills").getAsInt() == 1 && bedwars.get("bedsBroken").getAsInt() == 1, "the BedWars game was not counted correctly: " + stats);
            check(stats.has("DUEL_MODES") && stats.getAsJsonObject("DUEL_MODES").has("Classic Duel"), "the duel mode was not counted");
            open("Statistics");
        });
        shot("74-statistics");
        step(5, () -> mc.setScreen(null));
    }

    /** Lets the automation modules act on a real inventory, confirmed by the integrated server. */
    private void planInventory() {
        step(30, () -> onServer(player -> {
            clear(player);
            look(player, 0, 0);
            Inventory items = player.getInventory();
            for (int slot = 9; slot < 36; slot++) items.setItem(slot, ItemStack.EMPTY);
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
            items.setItem(12, new ItemStack(Items.ARROW, 47));
            items.setItem(14, new ItemStack(Items.DIAMOND_HELMET));
            items.setItem(20, new ItemStack(Items.GOLDEN_APPLE, 6));
            items.setItem(30, new ItemStack(Items.ARROW, 30));
        }));
        step(5, () -> {
            only("waypoints");
            PulseClient.modules().get("waypoints").onBindPressed();
            onServer(player -> player.teleportTo(player.getX(), player.getY(), player.getZ() - 12));
        });
        step(10, () -> { });
        shot("30-waypoint");
        step(5, () -> {
            only("auto_armor");
            mc.setScreen(new InventoryScreen(mc.player));
        });
        step(60, () -> onServer(player -> {
            check(player.getItemBySlot(EquipmentSlot.HEAD).is(Items.DIAMOND_HELMET), "auto_armor did not equip the better helmet");
            check(player.getInventory().getItem(14).is(Items.GOLDEN_HELMET), "auto_armor lost the old helmet");
        }));
        step(5, () -> {
            only("inventory_sort");
            ((InventorySort) PulseClient.modules().get("inventory_sort")).start((InventoryScreen) mc.screen);
        });
        step(120, () -> { });
        shot("31-sorted");
        step(5, () -> onServer(player -> {
            Inventory items = player.getInventory();
            List<Integer> arrows = new ArrayList<>();
            for (int slot = 9; slot < 36; slot++) if (items.getItem(slot).is(Items.ARROW)) arrows.add(items.getItem(slot).getCount());
            check(arrows.equals(List.of(64, 13)), "inventory_sort did not merge the arrows: " + arrows);
            for (int slot = 9; slot < 13; slot++) check(!items.getItem(slot).isEmpty(), "inventory_sort left slot " + slot + " empty");
            check(player.containerMenu.getCarried().isEmpty(), "inventory_sort left an item on the cursor");
        }));
        for (String page : new String[] {"Waypoints", "Screenshots", "Packs", "Servers", "Spotify", "Discord"}) {
            step(15, () -> {
                only("waypoints", "pack_profiles");
                open(page);
            });
            shot("40-" + page.toLowerCase(Locale.ROOT));
        }
        step(5, () -> mc.setScreen(null));
    }

    /** Compares frame times without Pulse modules, with the default ones and with all of them. */
    private void planCosmetics() {
        step(30, () -> onServer(player -> {
            player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            SmokeGame.time(player, 6000);
        }));
        for (String place : new String[] {"On the forehead", "Over the mouth"}) {
            boolean forehead = place.startsWith("On");
            step(25, () -> {
                only("cape", "bandana");
                ((ModeSetting) setting("cape", "design")).set(forehead ? "Royal" : "Aurora");
                ((ModeSetting) setting("bandana", "design")).set(forehead ? "Classic Red" : "Flames");
                ((ModeSetting) setting("bandana", "wear")).set(place);
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                turn(200, 5);
            });
            shot("90-cosmetics-back-" + (forehead ? 1 : 2));
            step(15, () -> { mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); });
            shot("91-cosmetics-front-" + (forehead ? 1 : 2));
        }
        step(20, () -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            open("Cosmetics");
        });
        shot("92-cosmetics-page");
        step(5, () -> mc.setScreen(null));
    }

    /** Hosts a real server with Mojang's file. It is still running at the end, so closing the game has to stop it. */
    private void planHost() {
        ServerHost host = PulseClient.host();
        // Another port than the 1.8.9 client, so both tests can run at the same time.
        step(1, () -> {
            for (Setting<?> setting : PulseClient.settings().hosting.settings()) if (setting.id().equals("port")) ((TextSetting) setting).set("25575");
        });
        step(10, () -> open("Servers"));
        shot("95-host-setup");
        step(5, () -> {
            host.acceptEula();
            host.start();
        });
        shot("96-host-start");
        when(() -> host.isRunning() || host.isOff(), () -> check(host.isRunning(), "the server did not start: " + host.problem()));
        step(30, () -> host.command("say Hello from the console"));
        shot("97-host-running");
        step(5, host::stop);
        when(host::isOff, () -> check(host.problem().isEmpty(), "stopping the server ended with: " + host.problem()));
        step(5, host::start);
        when(() -> host.isRunning() || host.isOff(), () -> check(host.isRunning(), "the server did not start again: " + host.problem()));
        step(5, () -> {
            if (host.isRunning()) host.join();
        });
        when(() -> !host.isRunning() || !host.players().isEmpty() && mc.level != null && mc.player != null && mc.screen == null, () -> check(!host.players().isEmpty(), "joining the own server failed"));
        step(60, () -> open("Servers"));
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

    private void planSpeed() {
        step(5, () -> {
            equipPlayer();
            PulseClient.settings().limitUnfocused.set(false);
        });
        measure("all off", module -> false);
        measure("defaults", Module::enabledByDefault);
        measure("all on", module -> true);
        measure("all off again", module -> false);
    }

    private void measure(String label, Predicate<Module> enabled) {
        step(5, () -> { for (Module module : PulseClient.modules().all()) module.setEnabled(enabled.test(module)); });
        step(40, () -> {
            frameTimes.clear();
            measuring = true;
        });
        step(160, () -> {
            measuring = false;
            Collections.sort(frameTimes);
            double median = frameTimes.get(frameTimes.size() / 2) / 1e6;
            double slow = frameTimes.get(frameTimes.size() * 99 / 100) / 1e6;
            performance.append(String.format(Locale.ROOT, "%-14s %5d frames  median %.2f ms  99%% %.2f ms%n", label, frameTimes.size(), median, slow));
        });
    }

    @SubscribeEvent public void onFrame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        long now = System.nanoTime();
        if (measuring) frameTimes.add(now - lastFrame);
        lastFrame = now;
    }

    private static void all(boolean enabled) { for (Module module : PulseClient.modules().all()) module.setEnabled(enabled); }

    private static void only(String... ids) {
        List<String> wanted = Arrays.asList(ids);
        for (String id : ids) if (PulseClient.modules().get(id) == null) throw new IllegalStateException(id);
        all(false);
        for (Module module : PulseClient.modules().all()) module.setEnabled(wanted.contains(module.id()));
    }

    private static Setting<?> setting(String module, String id) {
        for (Setting<?> setting : PulseClient.modules().get(module).settings()) if (setting.id().equals(id)) return setting;
        throw new IllegalStateException(module + "." + id);
    }

    private void open(String page) {
        PulseMenuScreen menu = new PulseMenuScreen(null);
        mc.setScreen(menu);
        menu.show(page);
    }

    private void showsContent(String id, boolean expected) {
        check(((HudModule) PulseClient.modules().get(id)).hasContent() == expected, id + (expected ? " shows nothing" : " is shown outside its game"));
    }

    private void select(int slot) { mc.player.getInventory().setSelectedSlot(slot); }

    private void turn(float yaw, float pitch) {
        mc.player.setYRot(yaw);
        mc.player.setXRot(pitch);
    }

    private static void look(ServerPlayer player, float yaw, float pitch) { player.connection.teleport(player.getX(), player.getY(), player.getZ(), yaw, pitch); }

    private void say(String text) { SmokeGame.say(text); }

    private void serverChat(String... lines) {
        onServer(player -> { for (String line : lines) player.sendSystemMessage(Component.literal(line)); });
    }

    private static Pig pig(ServerPlayer player, double x, double z) {
        Pig pig = new Pig(SmokeGame.PIG, player.level());
        pig.setPos(player.getX() + x, player.getY(), player.getZ() + z);
        pig.setNoAi(true);
        player.level().addFreshEntity(pig);
        return pig;
    }

    private static void clear(ServerPlayer player) {
        List<Entity> found = new ArrayList<>();
        for (Entity entity : player.level().getAllEntities()) if (!(entity instanceof ServerPlayer)) found.add(entity);
        found.forEach(Entity::discard);
    }

    private void sidebar(String title, String... lines) {
        onServer(player -> {
            Scoreboard scoreboard = player.level().getScoreboard();
            Objective old = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
            if (old != null) scoreboard.removeObjective(old);
            Objective objective = scoreboard.addObjective("game" + player.tickCount, ObjectiveCriteria.DUMMY, Component.literal(title), ObjectiveCriteria.RenderType.INTEGER, false, null);
            for (int i = 0; i < lines.length; i++) {
                // Servers put the text into the prefix of a team with an invisible name.
                String entry = "\u00a7" + Integer.toHexString(i) + "\u00a7r";
                PlayerTeam team = scoreboard.getPlayerTeam("line" + i);
                if (team == null) team = scoreboard.addPlayerTeam("line" + i);
                team.setPlayerPrefix(Component.literal(lines[i]));
                scoreboard.addPlayerToTeam(entry, team);
                scoreboard.getOrCreatePlayerScore(ScoreHolder.forNameOnly(entry), objective).set(lines.length - i);
            }
            scoreboard.setDisplayObjective(DisplaySlot.SIDEBAR, objective);
            // Without this the game shows no player list to a lone player.
            scoreboard.setDisplayObjective(DisplaySlot.LIST, objective);
        });
    }

    /** Gives armour, items and effects, so that HUD elements have live data. */
    private void equipPlayer() {
        sidebar("\u00a7e\u00a7lBED WARS", "\u00a77" + mc.getUser().getName(), "\u00a7fMap: \u00a7aLighthouse", "\u00a7fKills: \u00a7a4", "\u00a7ewww.example.net");
        onServer(player -> {
            player.setItemSlot(EquipmentSlot.HEAD, Stacks.worn(Items.GOLDEN_HELMET, 0.6f));
            player.setItemSlot(EquipmentSlot.CHEST, Stacks.worn(Items.DIAMOND_CHESTPLATE, 0.1f));
            player.setItemSlot(EquipmentSlot.LEGS, Stacks.worn(Items.IRON_LEGGINGS, 0.3f));
            player.setItemSlot(EquipmentSlot.FEET, Stacks.worn(Items.NETHERITE_BOOTS, 0.05f));
            Inventory items = player.getInventory();
            items.setItem(0, Stacks.worn(Items.DIAMOND_SWORD, 0.25f));
            items.setItem(1, new ItemStack(Items.BOW));
            items.setItem(12, new ItemStack(Items.ARROW, 47));
            items.setItem(20, new ItemStack(Items.GOLDEN_APPLE, 6));
            items.setItem(25, new ItemStack(Items.ENDER_PEARL, 16));
            player.addEffect(new MobEffectInstance(MobEffects.SPEED, 6000, 1));
            player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 2400, 0));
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
        for (Module module : PulseClient.modules().all()) if (module instanceof HudModule hud && !hud.placesItself()) elements.add(hud);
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

    /** Elements that place themselves must not cover each other. */
    private void checkPlaces() {
        float w = mc.getWindow().getGuiScaledWidth();
        float h = mc.getWindow().getGuiScaledHeight();
        List<HudModule> shown = new ArrayList<>();
        for (Module module : PulseClient.modules().all()) if (module.isEnabled() && module instanceof HudModule hud) shown.add(hud);
        for (HudModule a : shown) for (HudModule b : shown) {
            boolean apart = a == b || a.x(w, true) + a.width(true) <= b.x(w, true) || b.x(w, true) + b.width(true) <= a.x(w, true)
                    || a.y(h, true) + a.height(true) <= b.y(h, true) || b.y(h, true) + b.height(true) <= a.y(h, true);
            check(apart, a.id() + " was placed on " + b.id());
        }
    }

    private void when(BooleanSupplier ready, Runnable action) { steps.add(new Step(0, ready, action)); }

    private void step(int delay, Runnable action) { steps.add(new Step(delay, () -> true, action)); }

    private void check(boolean condition, String message) { if (!condition) failures.add(message); }

    /** After the picture has settled. */
    private void shot(String name) { shot(name, 8); }

    /** In the middle of something that ends quickly. */
    private void shotSoon(String name) { shot(name, 1); }

    private void shot(String name, int delay) {
        step(delay, () -> Screenshot.takeScreenshot(mc.getMainRenderTarget(), image -> {
            try (image) {
                Path folder = Files.createDirectories(mc.gameDirectory.toPath().resolve("screenshots"));
                image.writeToFile(folder.resolve(name + ".png"));
            } catch (IOException e) {
                failures.add(name + ": " + e);
            }
        }));
    }

    private void onServer(Consumer<ServerPlayer> action) {
        MinecraftServer server = mc.getSingleplayerServer();
        server.execute(() -> {
            try {
                action.accept(server.getPlayerList().getPlayer(mc.player.getUUID()));
            } catch (RuntimeException e) {
                failures.add("server task: " + e + " at " + Arrays.stream(e.getStackTrace()).limit(4).toList());
            }
        });
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || done || steps.isEmpty()) return;
        // Unlocked recipes would cover what the pictures should show.
        SmokeGame.clearToasts();
        Step step = steps.peek();
        waited++;
        if (waited > (part.equals("host") ? 4 : 1) * PATIENCE_TICKS) {
            failures.add("Waited too long with " + steps.size() + " steps left, screen " + mc.screen);
            finish();
            return;
        }
        if (waited <= step.delay() || !step.ready().getAsBoolean()) return;
        steps.poll();
        waited = 0;
        try {
            step.action().run();
        } catch (RuntimeException | Error e) {
            failures.add(e + " at " + Arrays.stream(e.getStackTrace()).limit(4).toList());
            finish();
        }
    }

    private void finish() {
        done = true;
        String result = failures.isEmpty() ? "PASS " + part + ", " + PulseClient.modules().all().size() + " modules\n" + performance : "FAIL\n" + String.join("\n", failures);
        try {
            Files.writeString(mc.gameDirectory.toPath().resolve("smoke-result.txt"), result);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        mc.stop();
    }
}

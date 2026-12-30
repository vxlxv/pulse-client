package dev.pulse.client.smoke;

import dev.pulse.client.PulseClient;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.module.Module;
import dev.pulse.client.ui.screen.HudEditorScreen;
import dev.pulse.client.ui.screen.MainMenuScreen;
import dev.pulse.client.ui.screen.PulseMenuScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Drives the real client through its features and writes smoke-result.txt. Active only with -Dpulse.smoke=true. */
public final class SmokeTest {
    private static final int PATIENCE_TICKS = 20 * 60;

    private record Step(int delay, BooleanSupplier ready, Runnable action) { }

    private final Minecraft mc = Minecraft.getInstance();
    private final Deque<Step> steps = new ArrayDeque<>();
    private final List<String> failures = new ArrayList<>();
    private int waited;
    private boolean done;

    public SmokeTest() {
        when(() -> mc.getOverlay() == null && mc.screen != null, () -> {
            check(mc.screen instanceof MainMenuScreen, "main menu was not replaced: " + mc.screen);
            mc.options.pauseOnLostFocus = false;
        });
        shot("01-main-menu");
        step(5, () -> mc.setScreen(new PulseMenuScreen(mc.screen)));
        shot("02-menu");
        step(5, this::createWorld);
        when(() -> mc.level != null && mc.player != null && mc.screen == null && mc.getOverlay() == null, () -> { });
        step(40, () -> onServer(player -> {
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
            player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
            player.getInventory().setItem(0, new ItemStack(Items.DIAMOND_SWORD));
            player.getInventory().setItem(1, new ItemStack(Items.ENDER_PEARL, 7));
            player.getInventory().setItem(2, new ItemStack(Items.COOKED_BEEF, 5));
            player.addEffect(new MobEffectInstance(MobEffects.SPEED, 1200, 1));
        }));
        step(20, () -> { });
        shot("10-hud-defaults");
        step(5, () -> PulseClient.modules().all().forEach(module -> module.setEnabled(true)));
        step(40, () -> {
            for (Module module : PulseClient.modules().all()) check(module.isEnabled(), module.id() + " switched itself off");
            mc.player.setXRot(40);
        });
        shot("11-hud-all");
        step(5, () -> mc.setScreen(new HudEditorScreen(null)));
        shot("12-hud-editor");
        step(5, () -> mc.setScreen(new PulseMenuScreen(null)));
        shot("13-menu-in-game");
        step(5, () -> mc.setScreen(null));
        step(5, () -> PulseClient.modules().all().forEach(module -> module.setEnabled(false)));
        step(5, this::finish);
    }

    private void when(BooleanSupplier ready, Runnable action) { steps.add(new Step(0, ready, action)); }

    private void step(int delay, Runnable action) { steps.add(new Step(delay, () -> true, action)); }

    private void check(boolean condition, String message) { if (!condition) failures.add(message); }

    private void shot(String name) {
        step(12, () -> Screenshot.takeScreenshot(mc.getMainRenderTarget(), image -> {
            try (image) {
                Path folder = Files.createDirectories(mc.gameDirectory.toPath().resolve("screenshots"));
                image.writeToFile(folder.resolve(name + ".png"));
            } catch (IOException e) {
                failures.add(name + ": " + e);
            }
        }));
    }

    private void createWorld() {
        LevelSettings settings = new LevelSettings("smoke", GameType.SURVIVAL, false, Difficulty.PEACEFUL, true, new GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures()), WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel("smoke", settings, new WorldOptions(1, false, false), WorldPresets::createFlatWorldDimensions, mc.screen);
    }

    private void onServer(Consumer<ServerPlayer> action) {
        mc.getSingleplayerServer().execute(() -> action.accept(mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID())));
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || done || steps.isEmpty()) return;
        Step step = steps.peek();
        waited++;
        if (waited > PATIENCE_TICKS) {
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
        String result = failures.isEmpty() ? "PASS " + PulseClient.modules().all().size() + " modules" : "FAIL\n" + String.join("\n", failures);
        try {
            Files.writeString(mc.gameDirectory.toPath().resolve("smoke-result.txt"), result);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        mc.stop();
    }
}

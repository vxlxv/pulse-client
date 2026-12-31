package dev.pulse.client.smoke;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.util.UUID;

/** What the test needs from the game and what differs between its versions. */
final class SmokeGame {
    static final Item PURPLE_WOOL = Items.WOOL.purple();
    static final EntityType<Pig> PIG = EntityTypes.PIG;

    private SmokeGame() { }

    static void time(ServerPlayer player, int ticks) {
        player.level().getServer().clockManager().setTotalTicks(player.registryAccess().getOrThrow(WorldClocks.OVERWORLD), ticks);
    }

    static void rain(ServerPlayer player, boolean rain) { player.level().getServer().setWeatherParameters(rain ? 0 : 6000, rain ? 6000 : 0, rain, false); }

    static ServerBossEvent dragonBar() { return new ServerBossEvent(UUID.randomUUID(), Component.literal("Ender Dragon"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS); }

    static void drop() {
        Minecraft mc = Minecraft.getInstance();
        mc.gameMode.dropItem(mc.player, false);
    }

    static void swing() { Minecraft.getInstance().player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false); }

    static void say(String text) { Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(Component.literal(text)); }

    static void clearToasts() { Minecraft.getInstance().gui.toastManager().clear(); }

    static void createWorld() {
        Minecraft mc = Minecraft.getInstance();
        LevelSettings settings = new LevelSettings("smoke", GameType.SURVIVAL, new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel("smoke", settings, new WorldOptions(1, false, false),
                registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), mc.gui.screen());
    }
}

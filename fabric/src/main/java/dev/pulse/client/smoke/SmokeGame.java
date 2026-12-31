package dev.pulse.client.smoke;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/** What the test needs from the game and what differs between its versions. */
final class SmokeGame {
    static final Item PURPLE_WOOL = Items.PURPLE_WOOL;
    static final EntityType<Pig> PIG = EntityType.PIG;

    private SmokeGame() { }

    static void time(ServerPlayer player, int ticks) { player.level().setDayTime(ticks); }

    static void rain(ServerPlayer player, boolean rain) { player.level().setWeatherParameters(rain ? 0 : 6000, rain ? 6000 : 0, rain, false); }

    static ServerBossEvent dragonBar() { return new ServerBossEvent(Component.literal("Ender Dragon"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS); }

    static void drop() { Minecraft.getInstance().player.drop(false); }

    static void swing() { Minecraft.getInstance().player.swing(InteractionHand.MAIN_HAND); }

    static void say(String text) { Minecraft.getInstance().gui.getChat().addMessage(Component.literal(text)); }

    static void clearToasts() { Minecraft.getInstance().getToastManager().clear(); }

    static void createWorld() {
        Minecraft mc = Minecraft.getInstance();
        LevelSettings settings = new LevelSettings("smoke", GameType.SURVIVAL, false, Difficulty.PEACEFUL, true, new GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures()), WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel("smoke", settings, new WorldOptions(1, false, false), WorldPresets::createFlatWorldDimensions, mc.screen);
    }
}

package dev.pulse.client.modules.minigames;

import dev.pulse.client.event.BlockUseEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.event.WorldRenderEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.WorldShapes;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;

import java.util.Set;

/** Marks only client-interacted chests and respects normal depth occlusion. */
final class ChestTracker extends Module {
    private final Minecraft mc = Minecraft.getInstance();
    private final GameTracker tracker;
    private final BooleanSetting skyWarsOnly = add(new BooleanSetting("skyWarsOnly", "SkyWars only", "Only track chests during SkyWars", false));
    private final ColorSetting color = add(new ColorSetting("color", "Chest colour", "", 0xCC22D3EE));
    private String lastWorld;
    private boolean wasSkyWarsOnly;

    ChestTracker(GameTracker tracker) {
        super("chest_tracker", "Chest Tracker", "Marks chests that you open, never unopened chests or blocks through walls", Category.MINIGAMES, "package-open");
        this.tracker = tracker;
    }

    @Override protected void onEnable() {
        tracker.moduleEnabled();
        tracker.clearChests();
        lastWorld = worldKey();
        wasSkyWarsOnly = skyWarsOnly.on();
    }

    @Override protected void onDisable() {
        tracker.moduleDisabled();
        tracker.clearChests();
        lastWorld = null;
    }

    @SubscribeEvent
    public void onInteract(BlockUseEvent event) {
        if (mc.level == null) return;
        resetIfNeeded();
        if (skyWarsOnly.on() && !"SKYWARS".equals(tracker.mode())) {
            tracker.clearChests();
            return;
        }
        BlockState state = mc.level.getBlockState(event.pos);
        if (!(state.getBlock() instanceof ChestBlock)) return;
        tracker.addChest(event.pos);
        if (state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) tracker.addChest(event.pos.relative(ChestBlock.getConnectedDirection(state)));
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        resetIfNeeded();
        if (skyWarsOnly.on() && !"SKYWARS".equals(tracker.mode())) tracker.clearChests();
    }

    @SubscribeEvent
    public void onRender(WorldRenderEvent event) {
        resetIfNeeded();
        if (mc.level == null || mc.player == null || skyWarsOnly.on() && !"SKYWARS".equals(tracker.mode())) return;
        Set<BlockPos> positions = tracker.chestPositions();
        if (positions.isEmpty()) return;
        for (BlockPos pos : positions) WorldShapes.outline(new AABB(pos).inflate(0.002), color.argb(), 2);
    }

    private void resetIfNeeded() {
        String world = worldKey();
        if (world == null || lastWorld != null && !lastWorld.equals(world)) tracker.clearChests();
        if (skyWarsOnly.on() && !wasSkyWarsOnly) tracker.clearChests();
        lastWorld = world;
        wasSkyWarsOnly = skyWarsOnly.on();
    }

    private String worldKey() {
        if (mc.level == null) return null;
        return mc.level.dimension().identifier() + ":" + System.identityHashCode(mc.level);
    }
}

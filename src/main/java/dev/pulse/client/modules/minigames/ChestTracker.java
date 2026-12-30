package dev.pulse.client.modules.minigames;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Set;

/** Marks only client-interacted chests and respects normal depth occlusion. */
final class ChestTracker extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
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
    public void onInteract(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || event.world == null || !event.world.isRemote
                || event.entityPlayer != mc.thePlayer || event.pos == null) return;
        resetIfNeeded();
        if (skyWarsOnly.on() && !"SKYWARS".equals(tracker.mode())) {
            tracker.clearChests();
            return;
        }
        Block block = event.world.getBlockState(event.pos).getBlock();
        if (!(block instanceof BlockChest)) return;
        BlockChest chest = (BlockChest) block;
        tracker.addChest(event.pos);
        for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
            BlockPos neighbor = event.pos.offset(facing);
            if (event.world.getBlockState(neighbor).getBlock() == chest) tracker.addChest(neighbor);
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        resetIfNeeded();
        if (skyWarsOnly.on() && !"SKYWARS".equals(tracker.mode())) tracker.clearChests();
    }

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        resetIfNeeded();
        if (mc.theWorld == null || mc.thePlayer == null || skyWarsOnly.on() && !"SKYWARS".equals(tracker.mode())) return;
        Set<BlockPos> positions = tracker.chestPositions();
        if (positions.isEmpty()) return;
        GlStateManager.enableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        for (BlockPos pos : positions) {
            double cx = mc.getRenderManager().viewerPosX;
            double cy = mc.getRenderManager().viewerPosY;
            double cz = mc.getRenderManager().viewerPosZ;
            AxisAlignedBB box = new AxisAlignedBB(pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1).offset(-cx, -cy, -cz);
            setColor(color.argb());
            RenderGlobal.drawSelectionBoundingBox(box);
        }
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.depthMask(true);
        GlStateManager.color(1, 1, 1, 1);
    }

    private void resetIfNeeded() {
        String world = worldKey();
        if (world == null || lastWorld != null && !lastWorld.equals(world)) tracker.clearChests();
        if (skyWarsOnly.on() && !wasSkyWarsOnly) tracker.clearChests();
        lastWorld = world;
        wasSkyWarsOnly = skyWarsOnly.on();
    }

    private String worldKey() {
        if (mc.theWorld == null) return null;
        return mc.theWorld.provider.getDimensionName() + ":" + mc.theWorld.provider.getDimensionId()
                + ":" + System.identityHashCode(mc.theWorld);
    }

    private static void setColor(int argb) {
        GlStateManager.color((argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f, (argb >>> 24) / 255f);
    }
}

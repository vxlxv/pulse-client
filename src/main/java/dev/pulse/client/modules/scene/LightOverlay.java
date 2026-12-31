package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.List;

/** Marks the ground where the game's own light rules let monsters appear. */
public final class LightOverlay extends Module {
    private static final int LIMIT = 600;

    private final NumberSetting radius = add(new NumberSetting("radius", "Radius", "", 10, 4, 20, 1, " blocks"));
    private final BooleanSetting night = add(new BooleanSetting("night", "Places that are dark only at night", "", true));
    private final ColorSetting always = add(new ColorSetting("always", "Colour at any time", "", 0xE0FF5C7A));
    private final ColorSetting onlyNight = add(new ColorSetting("onlyNight", "Colour at night", "", 0xE0FFB547), night::on);

    private List<double[]> dark = new ArrayList<>();
    private List<double[]> dim = new ArrayList<>();
    private int ticks;

    public LightOverlay() {
        super("light_overlay", "Light Overlay", "Crosses on the ground around you where monsters can appear", Category.WORLD, "lightbulb");
    }

    @Override protected void onDisable() { clear(); }

    private void clear() {
        dark = new ArrayList<>();
        dim = new ArrayList<>();
    }

    int marks() { return dark.size() + dim.size(); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END) return;
        if (mc.thePlayer == null) clear();
        else if (ticks++ % 10 == 0) scan(mc);
    }

    private void scan(Minecraft mc) {
        clear();
        int reach = radius.asInt();
        BlockPos feet = new BlockPos((int) Math.floor(mc.thePlayer.posX), (int) Math.floor(mc.thePlayer.posY), (int) Math.floor(mc.thePlayer.posZ));
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                for (int y = 3; y >= -5; y--) {
                    BlockPos position = feet.add(x, y, z);
                    if (!canStand(mc.theWorld, position)) continue;
                    if (mc.theWorld.getLightFor(EnumSkyBlock.BLOCK, position) > 7) continue;
                    boolean open = mc.theWorld.getLightFor(EnumSkyBlock.SKY, position) > 7;
                    if (open && !night.on() || marks() >= LIMIT) continue;
                    cross(open ? dim : dark, position);
                }
            }
        }
    }

    private static boolean canStand(World world, BlockPos position) {
        Block below = world.getBlockState(position.down()).getBlock();
        Block space = world.getBlockState(position).getBlock();
        return World.doesBlockHaveSolidTopSurface(world, position.down()) && below != Blocks.bedrock && below != Blocks.barrier
                && !space.isNormalCube() && !space.getMaterial().isLiquid() && !space.getMaterial().isSolid()
                && !world.getBlockState(position.up()).getBlock().isNormalCube();
    }

    private static void cross(List<double[]> marks, BlockPos position) {
        double x = position.getX();
        double y = position.getY() + 0.03;
        double z = position.getZ();
        marks.add(new double[] {x + 0.25, y, z + 0.25, x + 0.75, y, z + 0.75});
        marks.add(new double[] {x + 0.75, y, z + 0.25, x + 0.25, y, z + 0.75});
    }

    @SubscribeEvent public void onRender(RenderWorldLastEvent event) {
        WorldShapes.lines(dim, onlyNight.argb(), 2);
        WorldShapes.lines(dark, always.argb(), 2);
    }
}

package dev.pulse.client.modules.scene;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.event.WorldRenderEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.WorldShapes;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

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
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END) return;
        if (mc.player == null) clear();
        else if (ticks++ % 10 == 0) scan(mc);
    }

    private void scan(Minecraft mc) {
        clear();
        int reach = radius.asInt();
        BlockPos feet = new BlockPos((int) Math.floor(mc.player.getX()), (int) Math.floor(mc.player.getY()), (int) Math.floor(mc.player.getZ()));
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                for (int y = 3; y >= -5; y--) {
                    BlockPos position = feet.offset(x, y, z);
                    if (!canStand(mc.level, position)) continue;
                    if (mc.level.getBrightness(LightLayer.BLOCK, position) > 0) continue;
                    boolean open = mc.level.getBrightness(LightLayer.SKY, position) > 7;
                    if (open && !night.on() || marks() >= LIMIT) continue;
                    cross(open ? dim : dark, position);
                }
            }
        }
    }

    private static boolean canStand(ClientLevel level, BlockPos position) {
        BlockPos ground = position.below();
        BlockState below = level.getBlockState(ground);
        BlockState space = level.getBlockState(position);
        return below.isFaceSturdy(level, ground, Direction.UP) && !below.is(Blocks.BEDROCK) && !below.is(Blocks.BARRIER)
                && space.getCollisionShape(level, position).isEmpty() && space.getFluidState().isEmpty()
                && level.getBlockState(position.above()).getCollisionShape(level, position.above()).isEmpty();
    }

    private static void cross(List<double[]> marks, BlockPos position) {
        double x = position.getX();
        double y = position.getY() + 0.03;
        double z = position.getZ();
        marks.add(new double[] {x + 0.25, y, z + 0.25, x + 0.75, y, z + 0.75});
        marks.add(new double[] {x + 0.75, y, z + 0.25, x + 0.25, y, z + 0.75});
    }

    @SubscribeEvent public void onRender(WorldRenderEvent event) {
        WorldShapes.lines(dim, onlyNight.argb(), 2);
        WorldShapes.lines(dark, always.argb(), 2);
    }
}

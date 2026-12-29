package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import dev.pulse.client.setting.Setting;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Lights the surroundings of glowing items and burning entities on this client only; the world itself is not changed. */
public final class DynamicLights extends Module {
    private static final double RANGE = 48;
    private static final int MAX_RADIUS = 12;
    private static final double MOVE_TOLERANCE = 0.2;
    private static volatile LightField field = LightField.EMPTY;

    private final NumberSetting radius = add(new NumberSetting("radius", "Radius", "Larger looks better and costs more", 8, 4, MAX_RADIUS, 1, " blocks"));
    private final NumberSetting rate = add(new NumberSetting("rate", "Updates per second", "How often moving lights redraw their surroundings", 5, 1, 20, 1));
    private final NumberSetting maximum = add(new NumberSetting("maximum", "Light sources", "Only the nearest ones are used", 12, 1, 40, 1));

    private WorldClient world;
    private int ticks;

    public DynamicLights() {
        super("dynamic_lights", "Dynamic Lights", "Torches and other glowing items light the area when held or dropped", Category.VISUAL, "lightbulb");
    }

    @Override public String[] keywords() { return new String[] {"torch", "glow"}; }

    public static boolean hasLights() { return field.sources.length > 0; }

    /** Adds dynamic light to a packed light value. Safe to call from chunk builder threads. */
    public static int raise(int packed, BlockPos pos) { return field.raise(packed, pos.getX(), pos.getY(), pos.getZ()); }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++ticks < 20 / rate.asInt()) return;
        ticks = 0;
        update();
    }

    @Override protected void onSettingChanged(Setting<?> setting) {
        if (setting == radius && isEnabled()) replace(new LightField.Source[0]);
    }

    @Override protected void onDisable() { replace(new LightField.Source[0]); }

    private void update() {
        Minecraft mc = Minecraft.getMinecraft();
        Entity viewer = mc.getRenderViewEntity();
        if (mc.theWorld != world) {
            world = mc.theWorld;
            field = LightField.EMPTY;
        }
        if (world == null || viewer == null) return;
        List<Entity> glowing = new ArrayList<>();
        for (Entity entity : world.loadedEntityList) {
            if (level(entity) > 0 && entity.getDistanceSqToEntity(viewer) < RANGE * RANGE) glowing.add(entity);
        }
        glowing.sort(Comparator.comparingDouble(viewer::getDistanceSqToEntity));
        LightField.Source[] sources = new LightField.Source[Math.min(glowing.size(), maximum.asInt())];
        for (int i = 0; i < sources.length; i++) {
            Entity entity = glowing.get(i);
            LightField.Source fresh = new LightField.Source(entity.posX, entity.posY + entity.height * 0.6, entity.posZ, level(entity));
            LightField.Source known = find(field.sources, fresh);
            // Keeping the old object marks it as unmoved, so nothing around it is rebuilt.
            sources[i] = known == null ? fresh : known;
        }
        replace(sources);
    }

    private static LightField.Source find(LightField.Source[] sources, LightField.Source wanted) {
        for (LightField.Source source : sources) if (source.isNear(wanted, MOVE_TOLERANCE)) return source;
        return null;
    }

    private void replace(LightField.Source[] sources) {
        LightField old = field;
        field = sources.length == 0 ? LightField.EMPTY : new LightField(sources, radius.get());
        // The radius setting may just have shrunk, so clearing everything covers the largest possible area.
        int reach = sources.length == 0 ? MAX_RADIUS : radius.asInt();
        redrawMissing(old.sources, sources, reach);
        redrawMissing(sources, old.sources, reach);
    }

    /** Rebuilds the surroundings of every source in "from" that is not in "kept". */
    private void redrawMissing(LightField.Source[] from, LightField.Source[] kept, int reach) {
        if (world == null || world != Minecraft.getMinecraft().theWorld) return;
        for (LightField.Source source : from) {
            boolean unchanged = false;
            for (LightField.Source other : kept) unchanged |= other == source;
            if (unchanged) continue;
            int x = MathHelper.floor_double(source.x);
            int y = MathHelper.floor_double(source.y);
            int z = MathHelper.floor_double(source.z);
            world.markBlockRangeForRenderUpdate(x - reach, y - reach, z - reach, x + reach, y + reach, z + reach);
        }
    }

    private static int level(Entity entity) {
        if (entity.isBurning()) return 15;
        if (entity instanceof EntityItem) return level(((EntityItem) entity).getEntityItem());
        return entity instanceof EntityLivingBase ? level(((EntityLivingBase) entity).getHeldItem()) : 0;
    }

    private static int level(ItemStack stack) {
        if (stack == null) return 0;
        Item item = stack.getItem();
        if (item == Items.lava_bucket) return 15;
        if (item == Items.blaze_rod || item == Items.nether_star) return 10;
        if (item == Items.glowstone_dust || item == Items.blaze_powder) return 7;
        Block block = Block.getBlockFromItem(item);
        return block == null ? 0 : block.getLightValue();
    }
}

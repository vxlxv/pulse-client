package dev.pulse.client.modules.visual;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import dev.pulse.client.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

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

    private ClientLevel world;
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
        Minecraft mc = Minecraft.getInstance();
        Entity viewer = mc.getCameraEntity();
        if (mc.level != world) {
            world = mc.level;
            field = LightField.EMPTY;
        }
        if (world == null || viewer == null) return;
        List<Entity> glowing = new ArrayList<>();
        for (Entity entity : world.entitiesForRendering()) {
            if (level(entity) > 0 && entity.distanceToSqr(viewer) < RANGE * RANGE) glowing.add(entity);
        }
        glowing.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(viewer)));
        LightField.Source[] sources = new LightField.Source[Math.min(glowing.size(), maximum.asInt())];
        for (int i = 0; i < sources.length; i++) {
            Entity entity = glowing.get(i);
            LightField.Source fresh = new LightField.Source(entity.getX(), entity.getY() + entity.getBbHeight() * 0.6, entity.getZ(), level(entity));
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
        if (world == null || world != Minecraft.getInstance().level) return;
        for (LightField.Source source : from) {
            boolean unchanged = false;
            for (LightField.Source other : kept) unchanged |= other == source;
            if (unchanged) continue;
            int x = Mth.floor(source.x);
            int y = Mth.floor(source.y);
            int z = Mth.floor(source.z);
            Minecraft.getInstance().levelRenderer.setBlocksDirty(x - reach, y - reach, z - reach, x + reach, y + reach, z + reach);
        }
    }

    private static int level(Entity entity) {
        if (entity.isOnFire()) return 15;
        if (entity instanceof ItemEntity item) return level(item.getItem());
        return entity instanceof LivingEntity living ? Math.max(level(living.getMainHandItem()), level(living.getOffhandItem())) : 0;
    }

    private static int level(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        Item item = stack.getItem();
        if (item == Items.LAVA_BUCKET) return 15;
        if (item == Items.BLAZE_ROD || item == Items.NETHER_STAR) return 10;
        if (item == Items.GLOWSTONE_DUST || item == Items.BLAZE_POWDER) return 7;
        return item instanceof BlockItem block ? block.getBlock().defaultBlockState().getLightEmission() : 0;
    }
}

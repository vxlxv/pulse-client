package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityItem;

public final class EntityDistance extends Module {
    private static EntityDistance instance;

    private final NumberSetting mobs = add(new NumberSetting("mobs", "Mobs", "", 48, 8, 128, 4, " blocks"));
    private final NumberSetting items = add(new NumberSetting("items", "Dropped items", "", 24, 4, 64, 4, " blocks"));
    private final NumberSetting stands = add(new NumberSetting("stands", "Armour stands", "", 32, 4, 128, 4, " blocks"));
    private final NumberSetting frames = add(new NumberSetting("frames", "Item frames and paintings", "", 24, 4, 64, 4, " blocks"));

    public EntityDistance() {
        super("entity_distance", "Entity Distance", "Skips distant mobs, items and decorations for more FPS. Players are always drawn", Category.PERFORMANCE, "scan");
        instance = this;
    }

    public static boolean skips(Entity entity, double x, double y, double z) {
        if (instance == null || !instance.isEnabled()) return false;
        NumberSetting limit = instance.limit(entity);
        return limit != null && entity.getDistanceSq(x, y, z) > limit.get() * limit.get();
    }

    private NumberSetting limit(Entity entity) {
        if (entity instanceof EntityItem) return items;
        if (entity instanceof EntityArmorStand) return stands;
        if (entity instanceof EntityHanging) return frames;
        // Bosses are visible from afar for a reason.
        return entity instanceof EntityLiving && !(entity instanceof IBossDisplayData) ? mobs : null;
    }
}

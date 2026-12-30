package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.item.ItemEntity;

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
        return limit != null && entity.distanceToSqr(x, y, z) > limit.get() * limit.get();
    }

    private NumberSetting limit(Entity entity) {
        if (entity instanceof ItemEntity) return items;
        if (entity instanceof ArmorStand) return stands;
        if (entity instanceof HangingEntity) return frames;
        // Bosses are visible from afar for a reason.
        return entity instanceof Mob && !(entity instanceof EnderDragon) && !(entity instanceof WitherBoss) ? mobs : null;
    }
}

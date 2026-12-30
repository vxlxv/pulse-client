package dev.pulse.client.modules.visual;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.WorldRenderEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Theme;
import dev.pulse.client.render.WorldShapes;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Outlines the real bounding boxes. Reads them only; sizes and hit detection stay untouched. */
public final class Hitboxes extends Module {
    private static final double LOOK_LENGTH = 2;

    private final BooleanSetting players = add(new BooleanSetting("players", "Players", "", true));
    private final BooleanSetting mobs = add(new BooleanSetting("mobs", "Mobs", "Animals and monsters", true));
    private final BooleanSetting items = add(new BooleanSetting("items", "Dropped items", "", false));
    private final BooleanSetting projectiles = add(new BooleanSetting("projectiles", "Projectiles", "", true));
    private final BooleanSetting others = add(new BooleanSetting("others", "Other entities", "Armour stands, boats, item frames and so on", false));
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", 0xCC22D3EE));
    private final BooleanSetting highlight = add(new BooleanSetting("highlight", "Highlight target", "Use another colour for the entity you can hit", true));
    private final ColorSetting targetColor = add(new ColorSetting("targetColor", "Target colour", "", Theme.DANGER), highlight::on);
    private final NumberSetting lineWidth = add(new NumberSetting("lineWidth", "Line width", "", 1.5, 0.5, 5, 0.5, " px"));
    private final BooleanSetting eyeLine = add(new BooleanSetting("eyeLine", "Eye line", "Marks the eye height", false));
    private final BooleanSetting lookVector = add(new BooleanSetting("lookVector", "Look direction", "Shows where the entity is looking", false));
    private final NumberSetting distance = add(new NumberSetting("distance", "Maximum distance", "", 48, 4, 128, 4, " blocks"));

    public Hitboxes() {
        super("hitboxes", "Hitboxes", "Shows entity hitboxes at their real size, never through walls", Category.COMBAT, "box");
    }

    private boolean shows(Entity entity) {
        if (entity instanceof Player) return players.on();
        if (entity instanceof ItemEntity) return items.on();
        if (entity instanceof Projectile) {
            return projectiles.on();
        }
        return entity instanceof LivingEntity && !(entity instanceof ArmorStand) ? mobs.on() : others.on();
    }

    @SubscribeEvent public void onRender(WorldRenderEvent event) {
        Minecraft mc = Minecraft.getInstance();
        Entity viewer = mc.getCameraEntity();
        if (mc.level == null || viewer == null) return;
        double limit = distance.get() * distance.get();
        Entity target = mc.hitResult instanceof EntityHitResult hit ? hit.getEntity() : null;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity == viewer && mc.options.getCameraType().isFirstPerson() || entity.isInvisible() || !shows(entity)) continue;
            if (entity.distanceToSqr(viewer) > limit) continue;
            // Moves the box from its position at the last tick to where the entity is drawn.
            Vec3 at = WorldShapes.position(entity, event.partialTicks);
            AABB box = entity.getBoundingBox().move(at.subtract(entity.position()));
            int argb = highlight.on() && entity == target ? targetColor.argb() : color.argb();
            WorldShapes.outline(box, argb, lineWidth.asFloat());
            if (!(entity instanceof LivingEntity)) continue;
            Vec3 eye = at.add(0, entity.getEyeHeight(), 0);
            if (eyeLine.on()) WorldShapes.outline(new AABB(box.minX, eye.y, box.minZ, box.maxX, eye.y, box.maxZ), argb, lineWidth.asFloat());
            if (lookVector.on()) WorldShapes.line(eye, eye.add(entity.getViewVector(event.partialTicks).scale(LOOK_LENGTH)), argb, lineWidth.asFloat());
        }
    }
}

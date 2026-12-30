package dev.pulse.client.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ItemPhysics extends Module {
    /** Thickness up to which the game treats a model as a flat picture. */
    private static final double FLAT = 0.0625;
    private static ItemPhysics instance;

    private final NumberSetting spin = add(new NumberSetting("spin", "Spin while falling", "", 100, 0, 300, 10, "%"));

    public ItemPhysics() {
        super("item_physics", "Item Physics", "Dropped items tumble as they fall and lie flat on the ground", Category.VISUAL, "package");
        instance = this;
    }

    public static boolean isActive() { return instance != null && instance.isEnabled(); }

    /** Implemented on ItemEntityRenderState by a mixin. */
    public interface State {
        boolean pulse$airborne();
        void pulse$setAirborne(boolean airborne);
    }

    /** Positions one dropped item instead of vanilla's floating and turning. */
    public static void transform(PoseStack pose, float age, float offset, AABB model, boolean airborne) {
        boolean flat = model.getZsize() <= FLAT;
        float half = (float) (flat ? model.getZsize() : model.getYsize()) / 2;
        pose.translate(0, half + 0.01f, 0);
        pose.mulPose(Axis.YP.rotation(offset));
        if (airborne) pose.mulPose(Axis.XP.rotationDegrees(age * 20 * instance.spin.asFloat() / 100));
        else if (flat) pose.mulPose(Axis.XP.rotationDegrees(90));
        Vec3 center = model.getCenter();
        pose.translate(-center.x, -center.y, -center.z);
    }
}

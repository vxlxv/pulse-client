package dev.pulse.client.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

public final class FlatItems extends Module {
    private static FlatItems instance;

    private final BooleanSetting bob = add(new BooleanSetting("bob", "Float up and down", "", true));

    public FlatItems() {
        super("flat_items", "2D Items", "Dropped items are flat pictures that face you; wins over Item Physics", Category.VISUAL, "square");
        instance = this;
    }

    public static boolean isActive() { return instance != null && instance.isEnabled(); }

    /** Positions one dropped item instead of vanilla's floating and turning. */
    public static void transform(PoseStack pose, float age, float offset, AABB model, float cameraYaw) {
        float hover = instance.bob.on() ? Mth.sin(age / 10 + offset) * 0.1f + 0.1f : 0;
        pose.translate(0, hover - (float) model.minY + 0.06f, 0);
        pose.mulPose(Axis.YP.rotationDegrees(180 - cameraYaw));
        pose.scale(1, 1, 0.02f);
    }
}

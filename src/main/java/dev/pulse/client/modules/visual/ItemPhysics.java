package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.item.EntityItem;

public final class ItemPhysics extends Module {
    private static ItemPhysics instance;

    private final NumberSetting spin = add(new NumberSetting("spin", "Spin while falling", "", 100, 0, 300, 10, "%"));

    public ItemPhysics() {
        super("item_physics", "Item Physics", "Dropped items tumble as they fall and lie flat on the ground", Category.VISUAL, "package");
        instance = this;
    }

    public static boolean isActive() { return instance != null && instance.isEnabled(); }

    /** Positions one dropped item instead of vanilla's floating and turning. */
    public static void transform(EntityItem item, double x, double y, double z, float partialTicks, boolean block) {
        GlStateManager.translate((float) x, (float) y + (block ? 0.125f : 0.03f), (float) z);
        GlStateManager.rotate(item.hoverStart * 57.29578f, 0, 1, 0);
        if (!item.onGround && !item.isInWater()) {
            float angle = (item.getAge() + partialTicks) * 20 * instance.spin.asFloat() / 100;
            GlStateManager.rotate(angle, 1, 0, 0);
        } else if (!block) {
            GlStateManager.rotate(90, 1, 0, 0);
        }
        if (!block) GlStateManager.translate(0, -0.1f, 0);
    }
}

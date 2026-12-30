package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.MathHelper;

public final class FlatItems extends Module {
    private static FlatItems instance;

    private final BooleanSetting bob = add(new BooleanSetting("bob", "Float up and down", "", true));

    public FlatItems() {
        super("flat_items", "2D Items", "Dropped items are flat pictures that face you; wins over Item Physics", Category.VISUAL, "square");
        instance = this;
    }

    public static boolean isActive() { return instance != null && instance.isEnabled(); }

    public static void transform(EntityItem item, double x, double y, double z, float partialTicks, float cameraYaw) {
        float hover = instance.bob.on() ? MathHelper.sin((item.getAge() + partialTicks) / 10 + item.hoverStart) * 0.1f + 0.1f : 0;
        GlStateManager.translate((float) x, (float) y + hover + 0.125f, (float) z);
        GlStateManager.rotate(180 - cameraYaw, 0, 1, 0);
        GlStateManager.scale(1, 1, 0.02f);
    }
}

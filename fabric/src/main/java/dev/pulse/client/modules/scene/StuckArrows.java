package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public final class StuckArrows extends Module {
    private static StuckArrows instance;

    private final ModeSetting hide = add(new ModeSetting("hide", "Hide on", "", "Everyone", "Yourself"));

    public StuckArrows() {
        super("stuck_arrows", "Hide Stuck Arrows", "Removes the arrows that stick in players after a hit", Category.VISUAL, "arrow-up-right");
        instance = this;
    }

    public static boolean hides(Entity entity) {
        return instance != null && instance.isEnabled() && (instance.hide.is("Everyone") || entity == Minecraft.getInstance().player);
    }
}

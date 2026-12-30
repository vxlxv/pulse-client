package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public final class OwnNametag extends Module {
    private static OwnNametag instance;

    public OwnNametag() {
        super("own_nametag", "Own Nametag", "Shows your own name above your head in third person", Category.VISUAL, "tag");
        instance = this;
    }

    public static boolean shows(Entity entity) {
        Minecraft mc = Minecraft.getInstance();
        return instance != null && instance.isEnabled() && entity == mc.player && !entity.isInvisible() && Minecraft.renderNames();
    }
}

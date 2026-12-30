package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

public final class OwnNametag extends Module {
    private static OwnNametag instance;

    public OwnNametag() {
        super("own_nametag", "Own Nametag", "Shows your own name above your head in third person", Category.VISUAL, "tag");
        instance = this;
    }

    public static boolean shows(Entity entity) {
        Minecraft mc = Minecraft.getMinecraft();
        // Inventory screens draw the player without a shadow; there the name would be in the way.
        return instance != null && instance.isEnabled() && entity == mc.thePlayer && !entity.isInvisible() && Minecraft.isGuiEnabled() && mc.getRenderManager().isRenderShadow();
    }
}

package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;
import java.util.Locale;

public final class TntTimer extends Module {
    private static final int FUSE = 80;

    private final NumberSetting size = add(new NumberSetting("size", "Text size", "", 1, 0.5, 2, 0.1, "x"));
    private final NumberSetting distance = add(new NumberSetting("distance", "Maximum distance", "", 32, 8, 64, 4, " blocks"));

    public TntTimer() {
        super("tnt_timer", "TNT Timer", "Shows above lit TNT how many seconds are left. Assumes the normal fuse of 4 seconds", Category.VISUAL, "bomb");
    }

    static String text(float ticks) { return String.format(Locale.ROOT, "%.1f", Math.max(0, ticks) / 20); }

    @SubscribeEvent public void onRender(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.getRenderViewEntity() == null) return;
        RenderManager camera = mc.getRenderManager();
        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (!(entity instanceof EntityTNTPrimed) || entity.getDistanceToEntity(mc.getRenderViewEntity()) > distance.get()) continue;
            float left = ((EntityTNTPrimed) entity).fuse - event.partialTicks;
            String text = text(left);
            GlStateManager.pushMatrix();
            GlStateManager.translate(entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * event.partialTicks - camera.viewerPosX,
                    entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * event.partialTicks - camera.viewerPosY + 1.45,
                    entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * event.partialTicks - camera.viewerPosZ);
            GlStateManager.rotate(-camera.playerViewY, 0, 1, 0);
            GlStateManager.rotate(mc.gameSettings.thirdPersonView == 2 ? -camera.playerViewX : camera.playerViewX, 1, 0, 0);
            float scale = 0.035f * size.asFloat();
            GlStateManager.scale(-scale, -scale, scale);
            GlStateManager.enableDepth();
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            mc.fontRendererObj.drawString(text, -mc.fontRendererObj.getStringWidth(text) / 2, 0, Colors.mix(Theme.DANGER, Theme.SUCCESS, Math.max(0, Math.min(1, left / FUSE))));
            GlStateManager.disableBlend();
            GlStateManager.color(1, 1, 1, 1);
            GlStateManager.popMatrix();
        }
    }
}

package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

/** A ring or hat over the own player in third person. Nobody else sees it. */
public final class Halo extends Module {
    private static final int SEGMENTS = 48;

    private final ModeSetting style = add(new ModeSetting("style", "Style", "", "Halo", "Hat"));
    private final ColorSetting first = add(new ColorSetting("first", "First colour", "", 0xD08B5CFF));
    private final ColorSetting second = add(new ColorSetting("second", "Second colour", "", 0xD022D3EE));
    private final NumberSetting size = add(new NumberSetting("size", "Size", "", 1, 0.5, 2, 0.1, "x"));

    public Halo() {
        super("halo", "Halo and Hat", "Puts a glowing ring or a hat on your head in third person. Only you can see it", Category.VISUAL, "circle-dashed");
    }

    @SubscribeEvent public void onPlayer(RenderPlayerEvent.Post event) {
        if (event.entityPlayer != Minecraft.getMinecraft().thePlayer || event.entityPlayer.isInvisible()) return;
        boolean hat = style.is("Hat");
        float radius = (hat ? 0.6f : 0.3f) * size.asFloat();
        GlStateManager.pushMatrix();
        GlStateManager.translate(event.x, event.y + event.entityPlayer.height + (event.entityPlayer.isSneaking() ? -0.15 : 0.1) + (hat ? 0 : 0.12), event.z);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        WorldRenderer buffer = Tessellator.getInstance().getWorldRenderer();
        buffer.begin(GL11.GL_TRIANGLE_STRIP, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i <= SEGMENTS; i++) {
            double angle = Math.PI * 2 * i / SEGMENTS;
            int argb = Colors.mix(first.argb(), second.argb(), (float) (1 - Math.cos(angle)) / 2);
            if (hat) vertex(buffer, 0, 0.3f * size.asFloat(), 0, argb);
            else vertex(buffer, Math.cos(angle) * radius * 0.8, 0, Math.sin(angle) * radius * 0.8, argb);
            vertex(buffer, Math.cos(angle) * radius, 0, Math.sin(angle) * radius, argb);
        }
        Tessellator.getInstance().draw();
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }

    private static void vertex(WorldRenderer buffer, double x, double y, double z, int argb) {
        buffer.pos(x, y, z).color(argb >> 16 & 255, argb >> 8 & 255, argb & 255, argb >>> 24).endVertex();
    }
}

package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Textures;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;

/** A drawn cape on the own player. Nobody else sees it. */
public final class Cape extends Module {
    private static final int SCALE = 8;
    private static final float[][] BEAT = {{0, 0}, {.24f, 0}, {.36f, -.42f}, {.54f, .5f}, {.68f, -.16f}, {.76f, 0}, {1, 0}};
    private static final Identifier LOCATION = Identifier.fromNamespaceAndPath("pulse", "cape");
    private static Cape instance;

    private final ColorSetting top = add(new ColorSetting("top", "Upper colour", "", 0xFF8B5CFF));
    private final ColorSetting bottom = add(new ColorSetting("bottom", "Lower colour", "", 0xFF22D3EE));
    private final BooleanSetting emblem = add(new BooleanSetting("emblem", "Pulse emblem", "", true));

    private boolean loaded;

    public Cape() {
        super("cape", "Pulse Cape", "A cape in your colours. Only you can see it", Category.VISUAL, "shirt");
        instance = this;
    }

    @Override protected void onSettingChanged(Setting<?> setting) { release(); }

    @Override protected void onDisable() { release(); }

    private void release() {
        if (loaded) Minecraft.getInstance().getTextureManager().release(LOCATION);
        loaded = false;
    }

    /** The skin with the cape added, or the original for other players. */
    public static PlayerSkin replace(Object player, PlayerSkin original) {
        if (instance == null || !instance.isEnabled() || player != Minecraft.getInstance().player) return original;
        if (!instance.loaded) {
            Minecraft.getInstance().getTextureManager().register(LOCATION, Textures.of("pulse cape", instance.paint()));
            instance.loaded = true;
        }
        return new PlayerSkin(original.body(), new ClientAsset.ResourceTexture(LOCATION, LOCATION), original.elytra(), original.model(), original.secure());
    }

    /** Vanilla layout, 64x32: outside at 1..11, inside at 12..22, both 1..17 down, edges around them. */
    BufferedImage paint() {
        BufferedImage image = new BufferedImage(64 * SCALE, 32 * SCALE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, SCALE, new Color(top.argb() | 0xFF000000), 0, 17 * SCALE, new Color(bottom.argb() | 0xFF000000)));
        g.fillRect(0, 0, 22 * SCALE, 17 * SCALE);
        if (emblem.on()) {
            Path2D line = new Path2D.Float();
            for (float[] point : BEAT) {
                float x = (2.5f + point[0] * 7) * SCALE;
                float y = (8 + point[1] * 5) * SCALE;
                if (line.getCurrentPoint() == null) line.moveTo(x, y);
                else line.lineTo(x, y);
            }
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(0.8f * SCALE, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(line);
        }
        g.dispose();
        return image;
    }
}

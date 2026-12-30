package dev.pulse.client.modules.visual;

import com.mojang.blaze3d.platform.NativeImage;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;

/** Replaces the two textures of the shimmer by coloured copies while enabled. */
public final class EnchantmentGlint extends Module {
    private static final Identifier[] TEXTURES = {ItemRenderer.ENCHANTED_GLINT_ITEM, ItemRenderer.ENCHANTED_GLINT_ARMOR};

    private final BooleanSetting hide = add(new BooleanSetting("hide", "Hide the glint", "", false));
    private final BooleanSetting rainbow = add(new BooleanSetting("rainbow", "Rainbow", "", false), () -> !hide.on());
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "Opacity sets the brightness", 0xFF22D3EE), () -> !hide.on() && !rainbow.on());

    public EnchantmentGlint() {
        super("enchantment_glint", "Custom Enchantment Glint", "Changes the colour of the shimmer on enchanted items and armour", Category.VISUAL, "sparkles");
    }

    private int rgb() {
        if (hide.on()) return 0;
        if (rainbow.on()) return Color.HSBtoRGB(System.currentTimeMillis() % 4000 / 4000f, 0.7f, 0.8f) & 0xFFFFFF;
        // The glint is added to the picture, so darker means weaker.
        return Colors.mix(0, color.argb() & 0xFFFFFF, (color.argb() >>> 24) / 255.0) & 0xFFFFFF;
    }

    /** Colour the textures currently have; -1 for the original. */
    private int applied = -1;

    @Override protected void onDisable() { if (applied != -1) restore(); }

    /** Not while the game starts, when there are no textures yet. */
    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().getOverlay() != null) return;
        int wanted = rgb();
        if (wanted == applied) return;
        for (Identifier texture : TEXTURES) paint(texture, wanted);
        applied = wanted;
    }

    private static void paint(Identifier texture, int rgb) {
        Minecraft mc = Minecraft.getInstance();
        try (InputStream input = mc.getResourceManager().open(texture)) {
            NativeImage image = NativeImage.read(input);
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) image.setPixel(x, y, tint(image.getPixel(x, y), rgb));
            }
            mc.getTextureManager().register(texture, new DynamicTexture(() -> "pulse glint", image));
        } catch (IOException e) {
            LogManager.getLogger("Pulse/Glint").warn("Could not colour {}: {}", texture, e.toString());
        }
    }

    private void restore() {
        applied = -1;
        for (Identifier texture : TEXTURES) Minecraft.getInstance().getTextureManager().registerAndLoad(texture, new SimpleTexture(texture));
    }

    /** The colour in the brightness of the original pixel. */
    static int tint(int pixel, int rgb) {
        int light = Math.max(pixel >> 16 & 255, Math.max(pixel >> 8 & 255, pixel & 255));
        return pixel & 0xFF000000 | Colors.mix(0, rgb, light / 255.0) & 0xFFFFFF;
    }
}

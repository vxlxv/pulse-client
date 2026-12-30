package dev.pulse.client.modules.cosmetics;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

import java.awt.image.BufferedImage;

/** A drawn cape on the own player. Nobody else sees it. */
public final class Cape extends Module {
    private static Cape instance;

    final ModeSetting design = add(new ModeSetting("design", "Design", "Also on the Cosmetics page", CosmeticArt.CAPES));
    private final ColorSetting top = add(new ColorSetting("top", "Upper colour", "", 0xFF8B5CFF), this::isCustom);
    private final ColorSetting bottom = add(new ColorSetting("bottom", "Lower colour", "", 0xFF22D3EE), this::isCustom);
    private final BooleanSetting emblem = add(new BooleanSetting("emblem", "Pulse emblem", "", true), this::isCustom);

    private ResourceLocation location;

    public Cape() {
        super("cape", "Pulse Cape", "Twelve capes, one of them in your own colours. Only you can see it", Category.VISUAL, "shirt");
        instance = this;
    }

    @Override protected void onSettingChanged(Setting<?> setting) { release(); }

    @Override protected void onDisable() { release(); }

    private void release() {
        if (location != null) Minecraft.getMinecraft().getTextureManager().deleteTexture(location);
        location = null;
    }

    /** The cape to draw, or the original for other players. */
    public static ResourceLocation replace(Object player, ResourceLocation original) {
        if (instance == null || !instance.isEnabled() || player != Minecraft.getMinecraft().thePlayer) return original;
        if (instance.location == null) {
            instance.location = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("pulse_cape", new DynamicTexture(instance.paint()));
        }
        return instance.location;
    }

    private boolean isCustom() { return design.is(CosmeticArt.CUSTOM); }

    BufferedImage paint() { return CosmeticArt.cape(design.get(), top.argb(), bottom.argb(), emblem.on()); }

    BufferedImage preview(String name) { return CosmeticArt.capePreview(name, top.argb(), bottom.argb(), emblem.on()); }

    /** Changes whenever the picture of the own design does. */
    String ownColors() { return top.argb() + " " + bottom.argb() + " " + emblem.on(); }
}

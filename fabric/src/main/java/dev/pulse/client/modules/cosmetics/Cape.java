package dev.pulse.client.modules.cosmetics;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Textures;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

import java.awt.image.BufferedImage;

/** A drawn cape on the own player. Nobody else sees it. */
public final class Cape extends Module {
    private static final Identifier LOCATION = Identifier.fromNamespaceAndPath("pulse", "cape");
    private static Cape instance;

    final ModeSetting design = add(new ModeSetting("design", "Design", "Also on the Cosmetics page", CosmeticArt.CAPES));
    private final ColorSetting top = add(new ColorSetting("top", "Upper colour", "", 0xFF8B5CFF), this::isCustom);
    private final ColorSetting bottom = add(new ColorSetting("bottom", "Lower colour", "", 0xFF22D3EE), this::isCustom);
    private final BooleanSetting emblem = add(new BooleanSetting("emblem", "Pulse emblem", "", true), this::isCustom);

    private boolean loaded;

    public Cape() {
        super("cape", "Pulse Cape", "Twelve capes, one of them in your own colours. Only you can see it", Category.VISUAL, "shirt");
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

    private boolean isCustom() { return design.is(CosmeticArt.CUSTOM); }

    BufferedImage paint() { return CosmeticArt.cape(design.get(), top.argb(), bottom.argb(), emblem.on()); }

    BufferedImage preview(String name) { return CosmeticArt.capePreview(name, top.argb(), bottom.argb(), emblem.on()); }

    /** Changes whenever the picture of the own design does. */
    String ownColors() { return top.argb() + " " + bottom.argb() + " " + emblem.on(); }
}

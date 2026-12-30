package dev.pulse.client.modules.cosmetics;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** A cloth around the head of the own player. Nobody else sees it. Helmets hide it. */
public final class Bandana extends Module {
    /** Just outside the second layer of the skin. */
    private static final float INFLATE = 0.65f;

    final ModeSetting design = add(new ModeSetting("design", "Design", "Also on the Cosmetics page", CosmeticArt.BANDANAS));
    private final ModeSetting wear = add(new ModeSetting("wear", "Worn", "", "On the forehead", "Over the mouth"));
    private final BooleanSetting ends = add(new BooleanSetting("ends", "Loose ends", "Two ends behind the knot that move with you", true));
    private final ColorSetting first = add(new ColorSetting("first", "First colour", "", 0xFF8B5CFF), this::isCustom);
    private final ColorSetting second = add(new ColorSetting("second", "Second colour", "", 0xFF22D3EE), this::isCustom);

    private final Set<RenderPlayer> attached = Collections.newSetFromMap(new WeakHashMap<>());
    private ResourceLocation texture;

    public Bandana() {
        super("bandana", "Bandana", "Twelve bandanas for your forehead or mouth. Only you can see it", Category.VISUAL, "ribbon");
    }

    @Override protected void onSettingChanged(Setting<?> setting) { release(); }

    @Override protected void onDisable() { release(); }

    private void release() {
        if (texture != null) Minecraft.getMinecraft().getTextureManager().deleteTexture(texture);
        texture = null;
    }

    /** The two player renderers exist only after the game has started. */
    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        for (RenderPlayer renderer : Minecraft.getMinecraft().getRenderManager().getSkinMap().values()) {
            if (attached.add(renderer)) renderer.addLayer(new Layer(renderer));
        }
    }

    private boolean isCustom() { return design.is(CosmeticArt.CUSTOM); }

    private BufferedImage paint() { return CosmeticArt.bandana(design.get(), first.argb(), second.argb()); }

    BufferedImage preview(String name) { return CosmeticArt.bandanaPreview(name, first.argb(), second.argb()); }

    /** Changes whenever the picture of the own design does. */
    String ownColors() { return first.argb() + " " + second.argb(); }

    private final class Layer implements LayerRenderer<AbstractClientPlayer> {
        private final RenderPlayer renderer;
        private final ModelRenderer forehead;
        private final ModelRenderer mouth;

        Layer(RenderPlayer renderer) {
            this.renderer = renderer;
            forehead = cloth(0, -7, 2);
            mouth = cloth(10, -3, 3);
        }

        private ModelRenderer cloth(int textureY, int top, int height) {
            ModelBase model = new ModelBase() { };
            model.textureWidth = 64;
            model.textureHeight = 32;
            ModelRenderer band = new ModelRenderer(model, 0, textureY);
            band.addBox(-4, top, -4, 8, height, 8, INFLATE);
            ModelRenderer knot = new ModelRenderer(model, 32, 0);
            knot.addBox(-1, top, 4.4f, 2, 2, 1);
            band.addChild(knot);
            for (int side = -1; side <= 1; side += 2) {
                ModelRenderer end = new ModelRenderer(model, 40, 0);
                end.addBox(-1, 0, -0.5f, 2, 5, 1, -0.2f);
                end.setRotationPoint(side * 0.6f, top + 1.2f, 5);
                end.rotateAngleZ = side * -0.35f;
                band.addChild(end);
            }
            return band;
        }

        @Override public void doRenderLayer(AbstractClientPlayer player, float walk, float speed, float partialTicks, float age, float yaw, float pitch, float scale) {
            if (!isEnabled() || player != Minecraft.getMinecraft().thePlayer || player.isInvisible() || player.getCurrentArmor(3) != null) return;
            if (texture == null) texture = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("pulse_bandana", new DynamicTexture(paint()));
            ModelRenderer cloth = wear.is("Over the mouth") ? mouth : forehead;
            for (int i = 1; i <= 2; i++) {
                ModelRenderer end = (ModelRenderer) cloth.childModels.get(i);
                end.showModel = ends.on();
                end.rotateAngleX = 0.2f + Math.min(1, speed) * 0.7f + (float) Math.sin(age * 0.09f + i) * 0.06f + (float) Math.sin(walk + i) * 0.12f * Math.min(1, speed);
            }
            GlStateManager.pushMatrix();
            if (player.isSneaking()) GlStateManager.translate(0, 0.2f, 0);
            renderer.getMainModel().bipedHead.postRender(scale);
            GlStateManager.color(1, 1, 1, 1);
            renderer.bindTexture(texture);
            cloth.render(scale);
            GlStateManager.popMatrix();
        }

        @Override public boolean shouldCombineTextures() { return true; }
    }
}

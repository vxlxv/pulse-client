package dev.pulse.client.modules.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Textures;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.Setting;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

import java.awt.image.BufferedImage;

/** A cloth around the head of the own player. Nobody else sees it. Helmets hide it. */
public final class Bandana extends Module {
    private static final Identifier LOCATION = Identifier.fromNamespaceAndPath("pulse", "bandana");
    /** Just outside the second layer of the skin. */
    private static final float INFLATE = 0.65f;

    final ModeSetting design = add(new ModeSetting("design", "Design", "Also on the Cosmetics page", CosmeticArt.BANDANAS));
    private final ModeSetting wear = add(new ModeSetting("wear", "Worn", "", "On the forehead", "Over the mouth"));
    private final BooleanSetting ends = add(new BooleanSetting("ends", "Loose ends", "Two ends behind the knot that move with you", true));
    private final ColorSetting first = add(new ColorSetting("first", "First colour", "", 0xFF8B5CFF), this::isCustom);
    private final ColorSetting second = add(new ColorSetting("second", "Second colour", "", 0xFF22D3EE), this::isCustom);

    private boolean loaded;

    public Bandana() {
        super("bandana", "Bandana", "Twelve bandanas for your forehead or mouth. Only you can see it", Category.VISUAL, "ribbon");
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer<?> avatars) helper.register(new Layer(avatars));
        });
    }

    @Override protected void onSettingChanged(Setting<?> setting) { release(); }

    @Override protected void onDisable() { release(); }

    private void release() {
        if (loaded) Minecraft.getInstance().getTextureManager().release(LOCATION);
        loaded = false;
    }

    private boolean isCustom() { return design.is(CosmeticArt.CUSTOM); }

    private BufferedImage paint() { return CosmeticArt.bandana(design.get(), first.argb(), second.argb()); }

    BufferedImage preview(String name) { return CosmeticArt.bandanaPreview(name, first.argb(), second.argb()); }

    /** Changes whenever the picture of the own design does. */
    String ownColors() { return first.argb() + " " + second.argb(); }

    private final class Layer extends RenderLayer<AvatarRenderState, PlayerModel> {
        private final ModelPart forehead = cloth(0, -7, 2);
        private final ModelPart mouth = cloth(10, -3, 3);

        Layer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) { super(parent); }

        private static ModelPart cloth(int textureY, int top, int height) {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            root.addOrReplaceChild("band", CubeListBuilder.create().texOffs(0, textureY).addBox(-4, top, -4, 8, height, 8, new CubeDeformation(INFLATE)), PartPose.ZERO);
            root.addOrReplaceChild("knot", CubeListBuilder.create().texOffs(32, 0).addBox(-1, top, 4.4f, 2, 2, 1), PartPose.ZERO);
            for (int side = -1; side <= 1; side += 2) {
                root.addOrReplaceChild(side < 0 ? "end1" : "end2", CubeListBuilder.create().texOffs(40, 0).addBox(-1, 0, -0.5f, 2, 5, 1, new CubeDeformation(-0.2f)),
                        PartPose.offsetAndRotation(side * 0.6f, top + 1.2f, 5, 0, 0, side * -0.35f));
            }
            return LayerDefinition.create(mesh, 64, 32).bakeRoot();
        }

        @Override public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state, float yaw, float pitch) {
            Minecraft mc = Minecraft.getInstance();
            if (!isEnabled() || mc.player == null || state.id != mc.player.getId() || state.isInvisible || !state.headEquipment.isEmpty()) return;
            if (!loaded) {
                mc.getTextureManager().register(LOCATION, Textures.of("pulse bandana", paint()));
                loaded = true;
            }
            ModelPart cloth = wear.is("Over the mouth") ? mouth : forehead;
            float speed = Math.min(1, state.walkAnimationSpeed);
            for (int i = 1; i <= 2; i++) {
                ModelPart end = cloth.getChild("end" + i);
                end.visible = ends.on();
                end.xRot = 0.2f + speed * 0.7f + (float) Math.sin(state.ageInTicks * 0.09f + i) * 0.06f + (float) Math.sin(state.walkAnimationPos + i) * 0.12f * speed;
            }
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            collector.submitModelPart(cloth, pose, RenderTypes.entityCutoutNoCull(LOCATION), light, LivingEntityRenderer.getOverlayCoords(state, 0), null);
            pose.popPose();
        }
    }
}

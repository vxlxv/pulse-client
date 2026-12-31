package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.pulse.client.modules.scene.NametagStyle;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(SubmitNodeCollection.class)
public abstract class NameTagMixin {
    /** Only the readable text, not what shines through walls. */
    @ModifyArg(method = "nameTag", index = 3, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/TextFeatureRenderer$Content$Text;<init>(FFLnet/minecraft/util/FormattedCharSequence;ZIII)V"))
    private static boolean pulse$shadow(boolean shadow, @Local(argsOnly = true) Font.DisplayMode mode) { return shadow || mode == Font.DisplayMode.NORMAL && NametagStyle.shadow(); }

    @ModifyExpressionValue(method = "submitNameTag", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/state/OptionsRenderState;getBackgroundOpacity(F)F"))
    private float pulse$background(float opacity) { return NametagStyle.background(opacity); }

    @WrapOperation(method = "submitNameTag", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
    private void pulse$size(PoseStack pose, float x, float y, float z, Operation<Void> original) {
        float size = NametagStyle.size(1);
        original.call(pose, x * size, y * size, z * size);
    }
}

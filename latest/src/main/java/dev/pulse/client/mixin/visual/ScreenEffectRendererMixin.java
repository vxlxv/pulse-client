package dev.pulse.client.mixin.visual;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.pulse.client.modules.visual.LowFire;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ARGB;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
    @Inject(method = "buildFireQuad", at = @At("HEAD"))
    private static void pulse$fireHeight(TextureAtlasSprite sprite, VertexConsumer builder, Matrix4f pose, CallbackInfo ci) { pose.translate(0, -LowFire.drop(), 0); }

    @ModifyConstant(method = "buildFireQuad", constant = @Constant(intValue = 0xE5FFFFFF))
    private static int pulse$fireOpacity(int color) { return ARGB.multiplyAlpha(color, LowFire.opacity()); }
}

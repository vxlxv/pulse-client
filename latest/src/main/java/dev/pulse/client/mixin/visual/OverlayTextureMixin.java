package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import dev.pulse.client.render.HurtOverlay;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(OverlayTexture.class)
public abstract class OverlayTextureMixin {
    @ModifyReturnValue(method = "getTextureView", at = @At("RETURN"))
    private GpuTextureView pulse$hitColor(GpuTextureView original) { return HurtOverlay.replace(original); }
}

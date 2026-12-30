package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.scene.EntityShadows;
import dev.pulse.client.modules.scene.NametagStyle;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.Render;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Render.class)
public abstract class RenderMixin {
    @ModifyArg(method = "doRenderShadowAndFire", index = 4, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/Render;renderShadow(Lnet/minecraft/entity/Entity;DDDFF)V"))
    private float pulse$shadow(float strength) { return EntityShadows.strength(strength); }

    @ModifyArg(method = "renderLivingLabel", index = 3, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/WorldRenderer;color(FFFF)Lnet/minecraft/client/renderer/WorldRenderer;"))
    private float pulse$labelBackground(float alpha) { return NametagStyle.background(alpha); }

    @ModifyConstant(method = "renderLivingLabel", constant = @Constant(floatValue = 1.6f))
    private float pulse$labelSize(float size) { return NametagStyle.size(size); }

    @Redirect(method = "renderLivingLabel", at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I"))
    private int pulse$labelText(FontRenderer font, String text, int x, int y, int color) { return font.drawString(text, x, y, color, NametagStyle.shadow()); }
}

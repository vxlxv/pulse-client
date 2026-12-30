package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.visual.EnchantmentGlint;
import net.minecraft.client.renderer.entity.RenderItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(RenderItem.class)
public abstract class RenderItemMixin {
    @ModifyConstant(method = "renderEffect", constant = @Constant(intValue = -8372020))
    private int pulse$glintColor(int color) { return EnchantmentGlint.item(color); }
}

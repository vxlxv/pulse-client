package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.visual.FlatItems;
import dev.pulse.client.modules.visual.ItemPhysics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderEntityItem;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderEntityItem.class)
public abstract class RenderEntityItemMixin {
    @Shadow protected abstract int func_177078_a(ItemStack stack);

    /** Positions the item and returns how many copies are drawn for the stack. */
    @Inject(method = "func_177077_a", at = @At("HEAD"), cancellable = true)
    private void pulse$transform(EntityItem item, double x, double y, double z, float partialTicks, IBakedModel model, CallbackInfoReturnable<Integer> cir) {
        if (item.getEntityItem().getItem() == null) return;
        if (FlatItems.isActive()) FlatItems.transform(item, x, y, z, partialTicks, Minecraft.getMinecraft().getRenderManager().playerViewY);
        else if (ItemPhysics.isActive()) ItemPhysics.transform(item, x, y, z, partialTicks, model.isGui3d());
        else return;
        GlStateManager.color(1, 1, 1, 1);
        cir.setReturnValue(func_177078_a(item.getEntityItem()));
    }
}

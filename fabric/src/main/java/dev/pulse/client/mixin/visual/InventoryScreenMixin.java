package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin {
    /** The figure in menus never carries a name, whatever Own Nametag shows in the world. */
    @ModifyReturnValue(method = "extractRenderState", at = @At("RETURN"))
    private static EntityRenderState pulse$noName(EntityRenderState state, LivingEntity entity) {
        if (entity == Minecraft.getInstance().player) state.nameTag = null;
        return state;
    }
}

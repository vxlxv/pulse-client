package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityPortraitWidget.class)
public abstract class InventoryScreenMixin {
    /** The figure in menus never carries a name, whatever Own Nametag shows in the world. */
    @ModifyReturnValue(method = "extractRenderState(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("RETURN"))
    private static EntityRenderState pulse$noName(EntityRenderState state, Entity entity) {
        if (entity == Minecraft.getInstance().player) state.nameTag = null;
        return state;
    }
}

package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.pulse.client.modules.cosmetics.Cape;
import dev.pulse.client.modules.scene.FovEffects;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    @ModifyReturnValue(method = "getSkin", at = @At("RETURN"))
    private PlayerSkin pulse$cape(PlayerSkin skin) { return Cape.replace(this, skin); }

    @ModifyReturnValue(method = "getFieldOfViewModifier", at = @At("RETURN"))
    private float pulse$fovEffects(float factor, boolean firstPerson, float scale) { return FovEffects.apply((AbstractClientPlayer) (Object) this, factor, scale); }
}

package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.pulse.client.modules.visual.WeatherVisuals;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    /** This counter only drives the flash; the bolt itself is an entity. */
    @ModifyReturnValue(method = "getSkyFlashTime", at = @At("RETURN"))
    private int pulse$noFlash(int ticks) { return WeatherVisuals.hidesFlash() ? 0 : ticks; }
}

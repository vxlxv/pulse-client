package dev.pulse.client.mixin.gameplay;

import dev.pulse.client.event.AttackEntityEvent;
import dev.pulse.client.event.EventBus;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    @Inject(method = "attack", at = @At("HEAD"))
    private void pulse$attack(Player player, Entity target, CallbackInfo ci) { EventBus.INSTANCE.post(new AttackEntityEvent(target)); }
}

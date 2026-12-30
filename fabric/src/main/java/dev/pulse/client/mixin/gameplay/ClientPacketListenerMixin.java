package dev.pulse.client.mixin.gameplay;

import dev.pulse.client.modules.screen.PickupLog;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Shadow private ClientLevel level;

    /** Runs before the entity is removed, already on the main thread. */
    @Inject(method = "handleTakeItemEntity", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/multiplayer/ClientLevel;getEntity(I)Lnet/minecraft/world/entity/Entity;"))
    private void pulse$collected(ClientboundTakeItemEntityPacket packet, CallbackInfo ci) {
        PickupLog.collected(level.getEntity(packet.getItemId()), level.getEntity(packet.getPlayerId()));
    }
}

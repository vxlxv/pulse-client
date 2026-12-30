package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.screen.PickupLog;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S0DPacketCollectItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayClient.class)
public abstract class NetHandlerPlayClientMixin {
    @Shadow private WorldClient clientWorldController;

    /** Runs before the entity is removed, already on the main thread. */
    @Inject(method = "handleCollectItem", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/multiplayer/WorldClient;getEntityByID(I)Lnet/minecraft/entity/Entity;"))
    private void pulse$collected(S0DPacketCollectItem packet, CallbackInfo ci) {
        PickupLog.collected(clientWorldController.getEntityByID(packet.getCollectedItemEntityID()), clientWorldController.getEntityByID(packet.getEntityID()));
    }
}

package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.hud.NetGraph;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Counts packets for the net graph and never touches them. */
@Mixin(NetworkManager.class)
public abstract class NetworkManagerMixin {
    @Shadow @Final private EnumPacketDirection direction;

    @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/Packet;)V", at = @At("HEAD"))
    private void pulse$received(ChannelHandlerContext context, Packet packet, CallbackInfo ci) {
        // The integrated server has connections of its own.
        if (direction == EnumPacketDirection.CLIENTBOUND) NetGraph.received();
    }

    @Inject(method = "sendPacket(Lnet/minecraft/network/Packet;)V", at = @At("HEAD"))
    private void pulse$sent(Packet packet, CallbackInfo ci) { if (direction == EnumPacketDirection.CLIENTBOUND) NetGraph.sent(); }
}

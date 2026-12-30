package dev.pulse.client.mixin.gameplay;

import dev.pulse.client.modules.hud.NetGraph;
import dev.pulse.client.modules.screen.ServerTps;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observes packets for the net graph and the tick rate and never touches them. */
@Mixin(Connection.class)
public abstract class ConnectionMixin {
    @Shadow @Final private PacketFlow receiving;

    @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"))
    private void pulse$received(ChannelHandlerContext context, Packet<?> packet, CallbackInfo ci) {
        // The integrated server has connections of its own.
        if (receiving != PacketFlow.CLIENTBOUND) return;
        NetGraph.received();
        if (packet instanceof ClientboundSetTimePacket time) ServerTps.timeUpdate(time.gameTime());
    }

    @Inject(method = "sendPacket", at = @At("HEAD"))
    private void pulse$sent(Packet<?> packet, ChannelFutureListener listener, boolean flush, CallbackInfo ci) { if (receiving == PacketFlow.CLIENTBOUND) NetGraph.sent(); }
}

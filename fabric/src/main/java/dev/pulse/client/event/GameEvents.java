package dev.pulse.client.event;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.world.InteractionResult;

/** Passes on what Fabric already reports, so only the rest needs mixins. */
public final class GameEvents {
    private GameEvents() { }

    public static void connect() {
        EventBus bus = EventBus.INSTANCE;
        ClientTickEvents.START_CLIENT_TICK.register(mc -> bus.post(new TickEvent.ClientTickEvent(TickEvent.Phase.START)));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> bus.post(new TickEvent.ClientTickEvent(TickEvent.Phase.END)));
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> bus.post(new ItemTooltipEvent(stack, lines, type.isAdvanced())));
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, chat, time) -> bus.post(new ChatReceivedEvent(message)));
        ClientReceiveMessageEvents.GAME.register((message, actionBar) -> {
            if (!actionBar) bus.post(new ChatReceivedEvent(message));
        });
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (level.isClientSide()) bus.post(new BlockUseEvent(hit.getBlockPos()));
            return InteractionResult.PASS;
        });
    }
}

package dev.pulse.client.event;

import net.minecraft.network.chat.Component;

/** A chat or system message arrived. The action bar is not included. */
public final class ChatReceivedEvent extends Event {
    public final Component message;

    public ChatReceivedEvent(Component message) { this.message = message; }
}

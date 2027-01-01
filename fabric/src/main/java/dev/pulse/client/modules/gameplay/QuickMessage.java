package dev.pulse.client.modules.gameplay;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.TextSetting;
import net.minecraft.client.Minecraft;

public final class QuickMessage extends Module {
    private static final long PAUSE = 1500;

    private final TextSetting message = add(new TextSetting("message", "Message", "A chat message or a /command", "gg", 100));

    private long last;

    public QuickMessage() {
        super("quick_message", "Quick Message", "Its key sends one message of your choice, once per press", Category.SOCIAL, "send");
    }

    @Override public void onBindPressed() {
        Minecraft mc = Minecraft.getInstance();
        String text = message.get().trim();
        long now = System.currentTimeMillis();
        if (!isEnabled() || mc.player == null || text.isEmpty() || text.equals("/") || now - last < PAUSE) return;
        last = now;
        if (text.startsWith("/")) mc.player.connection.sendCommand(text.substring(1));
        else mc.player.connection.sendChat(text);
    }
}

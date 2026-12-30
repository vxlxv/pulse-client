package dev.pulse.client.modules.gameplay;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.mixin.gameplay.DisconnectedScreenAccessor;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Texts;
import dev.pulse.client.setting.NumberSetting;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.util.List;

public final class AutoReconnect extends Module {
    private static final long STABLE_MS = 30_000;

    private final NumberSetting delay = add(new NumberSetting("delay", "Delay", "Wait before reconnecting", 10, 5, 120, 5, " s"));
    private final NumberSetting attempts = add(new NumberSetting("attempts", "Attempts", "Stop after this many failures in a row", 3, 1, 10, 1));

    private ServerData server;
    private int used;
    private long joinedAt;
    private Screen screen;
    /** When to reconnect, or 0 when only the manual button is offered. */
    private long due;
    private Button reconnect;
    private Button cancel;
    private AbstractWidget back;

    public AutoReconnect() {
        super("auto_reconnect", "Auto Reconnect", "Reconnects after a lost connection, but never after a ban", Category.UTILITY, "refresh-cw");
        ScreenEvents.AFTER_INIT.register((mc, opened, width, height) -> onInit(opened));
    }

    @Override protected void onDisable() { due = 0; }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        // Minecraft forgets the server as soon as the world is unloaded.
        if (mc.getCurrentServer() != null) server = mc.getCurrentServer();
        long now = System.currentTimeMillis();
        if (mc.player == null) joinedAt = 0;
        else if (joinedAt == 0) joinedAt = now;
        else if (now - joinedAt > STABLE_MS) used = 0;
        if (mc.screen != screen || screen == null) return;
        arrange();
        if (due == 0) return;
        if (now >= due) {
            used++;
            connect();
            return;
        }
        reconnect.setMessage(Component.literal("Reconnect (" + ((due - now) / 1000 + 1) + ")"));
    }

    private void onInit(Screen opened) {
        if (!isEnabled() || !(opened instanceof DisconnectedScreen) || server == null) return;
        List<AbstractWidget> buttons = Screens.getButtons(opened);
        if (buttons.isEmpty()) return;
        // Minecraft initialises the same screen again in some cases; keep its countdown.
        if (opened != screen) {
            screen = opened;
            boolean automatic = used < attempts.asInt() && !BanDetection.isFinal(describe(((DisconnectedScreenAccessor) screen).pulse$details().reason()));
            due = automatic ? System.currentTimeMillis() + delay.asInt() * 1000L : 0;
        }
        back = buttons.get(buttons.size() - 1);
        reconnect = Button.builder(Component.literal("Reconnect"), button -> {
            used = 0;
            connect();
        }).build();
        cancel = Button.builder(Component.literal("Stop countdown"), button -> {
            due = 0;
            reconnect.setMessage(Component.literal("Reconnect"));
            arrange();
        }).build();
        arrange();
        buttons.add(reconnect);
        buttons.add(cancel);
    }

    /** Keeps both buttons below the one of the game, also after the window was resized. */
    private void arrange() {
        reconnect.setRectangle(due == 0 ? 200 : 98, 20, back.getX(), back.getY() + 24);
        cancel.setRectangle(98, 20, back.getX() + 102, back.getY() + 24);
        cancel.visible = due != 0;
    }

    /** The server to go back to. */
    public void remember(ServerData server) { this.server = server; }

    private void connect() {
        Screen parent = ((DisconnectedScreenAccessor) screen).pulse$parent();
        screen = null;
        due = 0;
        ServersPage.connect(parent, server);
    }

    /** The text and the translation keys in it, which are the same in every language. */
    private static String describe(Component message) {
        StringBuilder text = new StringBuilder(Texts.plain(message));
        keys(message, text);
        return text.toString();
    }

    private static void keys(Component part, StringBuilder text) {
        if (part.getContents() instanceof TranslatableContents translated) {
            text.append(' ').append(translated.getKey());
            for (Object argument : translated.getArgs()) if (argument instanceof Component inner) keys(inner, text);
        }
        for (Component sibling : part.getSiblings()) keys(sibling, text);
    }
}

package dev.pulse.client.modules.gameplay;

import dev.pulse.client.mixin.gameplay.GuiDisconnectedAccessor;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;


public final class AutoReconnect extends Module {
    private static final int RECONNECT = 7301;
    private static final int CANCEL = 7302;
    private static final long STABLE_MS = 30_000;

    private final NumberSetting delay = add(new NumberSetting("delay", "Delay", "Wait before reconnecting", 10, 5, 120, 5, " s"));
    private final NumberSetting attempts = add(new NumberSetting("attempts", "Attempts", "Stop after this many failures in a row", 3, 1, 10, 1));

    private ServerData server;
    private int used;
    private long joinedAt;
    private GuiScreen screen;
    /** When to reconnect, or 0 when only the manual button is offered. */
    private long due;
    private GuiButton reconnect;
    private GuiButton cancel;

    public AutoReconnect() {
        super("auto_reconnect", "Auto Reconnect", "Reconnects after a lost connection, but never after a ban", Category.UTILITY, "refresh-cw");
    }

    @Override protected void onDisable() { due = 0; }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        // Minecraft forgets the server as soon as the world is unloaded.
        if (mc.getCurrentServerData() != null) server = mc.getCurrentServerData();
        long now = System.currentTimeMillis();
        if (mc.thePlayer == null) joinedAt = 0;
        else if (joinedAt == 0) joinedAt = now;
        else if (now - joinedAt > STABLE_MS) used = 0;
        if (mc.currentScreen != screen || screen == null) return;
        if (due == 0) return;
        if (now >= due) {
            used++;
            connect();
            return;
        }
        reconnect.displayString = "Reconnect (" + ((due - now) / 1000 + 1) + ")";
    }

    @SubscribeEvent public void onInit(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!(event.gui instanceof GuiDisconnected) || server == null || event.buttonList.isEmpty()) return;
        // Resizing the window initialises the same screen again; keep its countdown.
        if (event.gui != screen) {
            screen = event.gui;
            boolean automatic = used < attempts.asInt() && !BanDetection.isFinal(describe(((GuiDisconnectedAccessor) screen).pulse$message()));
            due = automatic ? System.currentTimeMillis() + delay.asInt() * 1000L : 0;
        }
        GuiButton back = event.buttonList.get(0);
        reconnect = new GuiButton(RECONNECT, back.xPosition, back.yPosition + 24, due == 0 ? 200 : 98, 20, "Reconnect");
        cancel = new GuiButton(CANCEL, back.xPosition + 102, back.yPosition + 24, 98, 20, "Stop countdown");
        cancel.visible = due != 0;
        event.buttonList.add(reconnect);
        event.buttonList.add(cancel);
    }

    @SubscribeEvent public void onButton(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (event.gui != screen) return;
        if (event.button.id == RECONNECT) {
            used = 0;
            connect();
            event.setCanceled(true);
        } else if (event.button.id == CANCEL) {
            due = 0;
            cancel.visible = false;
            reconnect.width = 200;
            reconnect.displayString = "Reconnect";
            event.setCanceled(true);
        }
    }

    private void connect() {
        Minecraft mc = Minecraft.getMinecraft();
        GuiScreen parent = ((GuiDisconnectedAccessor) screen).pulse$parent();
        screen = null;
        due = 0;
        mc.displayGuiScreen(new GuiConnecting(parent, mc, server));
    }

    private static String describe(IChatComponent message) {
        StringBuilder text = new StringBuilder(EnumChatFormatting.getTextWithoutFormattingCodes(message.getUnformattedText()));
        for (IChatComponent part : message) {
            if (part instanceof ChatComponentTranslation) text.append(' ').append(((ChatComponentTranslation) part).getKey());
        }
        return text.toString();
    }
}

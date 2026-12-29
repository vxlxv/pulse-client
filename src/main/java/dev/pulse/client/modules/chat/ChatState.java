package dev.pulse.client.modules.chat;

import com.google.common.collect.MapMaker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/** What the chat modules share: when each message arrived, and which message a drawn line belongs to. */
public final class ChatState {
    /** Guava compares weak keys by identity, so equal messages stay separate and dropped ones are forgotten. */
    private static final Map<IChatComponent, Long> ARRIVAL = new MapMaker().weakKeys().makeMap();
    private static final Map<IChatComponent, IChatComponent> SOURCE = new MapMaker().weakKeys().makeMap();

    static ChatTabs tabs;
    static ChatSearch search;
    static ChatTimestamps timestamps;
    static ChatCopy copy;
    static ChatStyle style;

    private ChatState() { }

    static String plain(IChatComponent message) { return EnumChatFormatting.getTextWithoutFormattingCodes(message.getUnformattedText()); }

    static long arrival(IChatComponent message) { return ARRIVAL.getOrDefault(message, 0L); }

    /** The complete message a wrapped line was made from. */
    static IChatComponent source(IChatComponent line) { return SOURCE.getOrDefault(line, line); }

    /** Replaces vanilla's line wrapping: filters, adds the timestamp, then wraps. */
    public static List<IChatComponent> layout(IChatComponent message, int width, FontRenderer font) {
        ARRIVAL.putIfAbsent(message, System.currentTimeMillis());
        String plain = plain(message);
        if (tabs.isEnabled() && !tabs.accepts(plain) || search.isEnabled() && !search.accepts(plain)) return Collections.emptyList();
        IChatComponent shown = message;
        if (timestamps.isEnabled()) {
            // An empty root keeps the timestamp's colour from being inherited by the message.
            shown = new ChatComponentText("").appendSibling(timestamps.prefix(arrival(message))).appendSibling(message.createCopy());
        }
        List<IChatComponent> lines = GuiUtilRenderComponents.splitText(shown, width, font, false, false);
        for (IChatComponent line : lines) SOURCE.put(line, message);
        return lines;
    }

    /** Lays out the whole history again after a filter or format changed. */
    static void refresh() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.ingameGUI != null && mc.thePlayer != null) mc.ingameGUI.getChatGUI().refreshChat();
    }

    public static int historyLimit() { return style != null && style.isEnabled() ? style.history.asInt() : 100; }

    public static ChatStyle activeStyle() { return style != null && style.isEnabled() ? style : null; }

    public static boolean isReady() { return style != null; }
}

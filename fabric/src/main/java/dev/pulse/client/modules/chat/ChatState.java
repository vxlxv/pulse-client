package dev.pulse.client.modules.chat;

import com.google.common.collect.MapMaker;
import dev.pulse.client.service.Texts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/** What the chat modules share: when each message arrived, and which message a drawn line belongs to. */
public final class ChatState {
    /** Guava compares weak keys by identity, so equal messages stay separate and dropped ones are forgotten. */
    private static final Map<Component, Long> ARRIVAL = new MapMaker().weakKeys().makeMap();
    private static final Map<FormattedCharSequence, Component> SOURCE = new MapMaker().weakKeys().makeMap();

    static ChatTabs tabs;
    static ChatSearch search;
    static ChatTimestamps timestamps;
    static ChatCopy copy;
    static ChatStyle style;

    private ChatState() { }

    static String plain(Component message) { return Texts.plain(message); }

    static long arrival(Component message) { return ARRIVAL.getOrDefault(message, 0L); }

    /** The complete message a wrapped line was made from, or null. */
    static Component source(FormattedCharSequence line) { return SOURCE.get(line); }

    /** Replaces vanilla's line wrapping: filters, adds the timestamp, then wraps. */
    public static List<FormattedCharSequence> layout(Component message, int width, Font font) {
        ARRIVAL.putIfAbsent(message, System.currentTimeMillis());
        String plain = plain(message);
        if (tabs.isEnabled() && !tabs.accepts(plain) || search.isEnabled() && !search.accepts(plain)) return Collections.emptyList();
        MutableComponent shown = Component.empty();
        ChatStyle active = activeStyle();
        // Parts without a colour of their own take it from the root.
        if (active != null) {
            shown.withStyle(base -> base.withColor(active.text.argb() & 0xFFFFFF));
            if (!active.shadow.on()) shown.withStyle(base -> base.withShadowColor(0));
        }
        if (timestamps.isEnabled()) shown.append(timestamps.prefix(arrival(message)));
        List<FormattedCharSequence> lines = ComponentRenderUtils.wrapComponents(shown.append(message), width, font);
        for (FormattedCharSequence line : lines) if (line != FormattedCharSequence.EMPTY) SOURCE.put(line, message);
        return lines;
    }

    /** Lays out the whole history again after a filter or format changed. */
    static void refresh() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui != null && mc.player != null) mc.gui.getChat().rescaleChat();
    }

    public static int historyLimit() { return style != null && style.isEnabled() ? style.history.asInt() : 100; }

    public static ChatStyle activeStyle() { return style != null && style.isEnabled() ? style : null; }

    public static boolean isReady() { return style != null; }
}

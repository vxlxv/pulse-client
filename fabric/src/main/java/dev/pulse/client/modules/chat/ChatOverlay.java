package dev.pulse.client.modules.chat;

import dev.pulse.client.event.GuiOpenEvent;
import dev.pulse.client.event.ScreenEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.input.Keyboard;
import dev.pulse.client.input.Mouse;
import dev.pulse.client.mixin.chat.ChatComponentAccessor;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.ScaledResolution;
import dev.pulse.client.render.Theme;
import dev.pulse.client.ui.Ui;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** The strip between the chat and its input line that hosts tabs, search and export. */
final class ChatOverlay {
    private static final float HEIGHT = 12;
    private static final float SEARCH_WIDTH = 92;

    private final Minecraft mc = Minecraft.getInstance();
    private Ui ui = new Ui();
    private long lastFrame;

    private static boolean isVisible() {
        return ChatState.tabs.isEnabled() || ChatState.search.isEnabled() || ChatState.copy.isEnabled();
    }

    @SubscribeEvent public void onOpen(GuiOpenEvent event) {
        if (!(mc.screen instanceof ChatScreen) || event.gui instanceof ChatScreen) return;
        ui = new Ui();
        ChatState.search.setQuery("");
    }

    @SubscribeEvent public void onDraw(ScreenEvent.Draw event) {
        if (!(event.gui instanceof ChatScreen) || !isVisible()) return;
        long now = System.nanoTime();
        float delta = Math.min(0.1f, (now - lastFrame) / 1.0e9f);
        lastFrame = now;
        int scale = new ScaledResolution().getScaleFactor();
        Render2D.setPixelScale(scale);
        ui.begin(Mouse.x() / scale, Mouse.y() / scale, delta, Mouse.isButtonDown(0));
        try {
            draw(2, top(event.gui.height));
            ui.end(event.gui.width, event.gui.height);
        } finally {
            Render2D.resetClip();
        }
    }

    private static float top(int screenHeight) { return screenHeight - 27.5f; }

    private void draw(float x, float y) {
        if (ChatState.tabs.isEnabled()) {
            List<ChatFilter> filters = ChatState.tabs.filters();
            for (int i = 0; i < filters.size(); i++) {
                String name = filters.get(i).name;
                float w = Fonts.MEDIUM.width(name, 7) + 10;
                float on = ui.animate("tab" + i, i == ChatState.tabs.selected() ? 1 : ui.hovered(x, y, w, HEIGHT) ? 0.35f : 0, 16);
                Render2D.rounded(x, y, w, HEIGHT, 4, Colors.mix(Theme.HUD_BACKGROUND, Colors.withAlpha(Theme.primary(), 0xD0), on));
                Fonts.MEDIUM.draw(name, x + 5, y + 1.8f, 7, Colors.mix(Theme.TEXT_MUTED, Theme.TEXT, on));
                if (ui.clicked(x, y, w, HEIGHT)) ChatState.tabs.select(i);
                x += w + 3;
            }
        }
        if (ChatState.search.isEnabled()) {
            ChatState.search.setQuery(ui.textField("chat.search", ChatState.search.query(), "Search chat", "search", 60, x, y, SEARCH_WIDTH, HEIGHT));
            x += SEARCH_WIDTH + 3;
        }
        if (ChatState.copy.isEnabled() && ui.iconButton("chat.export", "download", "Save the chat history as a text file", x, y, HEIGHT, Theme.TEXT_MUTED)) {
            List<Component> history = new ArrayList<>();
            for (GuiMessage message : ((ChatComponentAccessor) mc.gui.getChat()).pulse$history()) history.add(message.content());
            ChatState.copy.export(history);
        }
    }

    @SubscribeEvent public void onMouse(ScreenEvent.Click event) {
        if (!(event.gui instanceof ChatScreen) || !isVisible()) return;
        if (!event.pressed) {
            ui.mouseReleased(event.button);
            return;
        }
        boolean onStrip = event.y >= top(event.gui.height) && event.y < top(event.gui.height) + HEIGHT;
        if (onStrip) {
            ui.mousePressed(event.button);
            event.setCanceled(true);
        } else {
            ui.clearFocus();
            if (event.button == 1 && ChatState.copy.isEnabled()) {
                Component message = messageAt(event.x, event.y, event.gui.height);
                if (message != null) ChatState.copy.copy(message);
            }
        }
    }

    @SubscribeEvent public void onKey(ScreenEvent.Key event) {
        if (!(event.gui instanceof ChatScreen) || !ui.hasFocus()) return;
        ui.keyTyped('\0', event.key);
        event.setCanceled(true);
    }

    @SubscribeEvent public void onTyped(ScreenEvent.Typed event) {
        if (!(event.gui instanceof ChatScreen) || !ui.hasFocus()) return;
        ui.keyTyped(event.character, Keyboard.KEY_NONE);
        event.setCanceled(true);
    }

    /** The message at a position in GUI units, or null. Matches the layout in ChatComponent.render. */
    private Component messageAt(double mouseX, double mouseY, int screenHeight) {
        ChatComponentAccessor chat = (ChatComponentAccessor) mc.gui.getChat();
        double scale = chat.pulse$scale();
        double x = mouseX / scale - 4;
        double up = Math.floor((screenHeight - 40) / scale) - mouseY / scale;
        if (x < -4 || up < 0 || x > chat.pulse$width() / scale + 4) return null;
        int row = (int) (up / chat.pulse$lineHeight());
        int index = row + chat.pulse$scroll();
        return row < mc.gui.getChat().getLinesPerPage() && index < chat.pulse$drawn().size() ? ChatState.source(chat.pulse$drawn().get(index).content()) : null;
    }
}

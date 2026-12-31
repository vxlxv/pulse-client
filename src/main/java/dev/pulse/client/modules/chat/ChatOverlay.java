package dev.pulse.client.modules.chat;

import dev.pulse.client.mixin.chat.GuiNewChatAccessor;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.List;

/** The strip between the chat and its input line that hosts tabs, search and export. */
final class ChatOverlay {
    private static final float HEIGHT = 12;
    private static final float SEARCH_WIDTH = 92;

    private final Minecraft mc = Minecraft.getMinecraft();
    private Ui ui = new Ui();
    private long lastFrame;

    private static boolean isVisible() {
        return ChatState.tabs.isEnabled() || ChatState.search.isEnabled() || ChatState.copy.isEnabled();
    }

    @SubscribeEvent public void onOpen(GuiOpenEvent event) {
        if (!(mc.currentScreen instanceof GuiChat) || event.gui instanceof GuiChat) return;
        ui = new Ui();
        ChatState.search.setQuery("");
    }

    @SubscribeEvent public void onDraw(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!(event.gui instanceof GuiChat) || !isVisible()) return;
        long now = System.nanoTime();
        float delta = Math.min(0.1f, (now - lastFrame) / 1.0e9f);
        lastFrame = now;
        int scale = new ScaledResolution(mc).getScaleFactor();
        Render2D.setPixelScale(scale);
        ui.begin(Mouse.getX() / (float) scale, (mc.displayHeight - Mouse.getY()) / (float) scale, delta, Mouse.isButtonDown(0));
        try {
            draw(2, top(event.gui.height));
            ui.end(event.gui.width, event.gui.height);
        } finally {
            Render2D.resetClip();
            GlStateManager.color(1, 1, 1, 1);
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
            List<IChatComponent> history = new ArrayList<>();
            for (ChatLine line : ((GuiNewChatAccessor) mc.ingameGUI.getChatGUI()).pulse$history()) history.add(line.getChatComponent());
            ChatState.copy.export(history);
        }
    }

    @SubscribeEvent public void onMouse(GuiScreenEvent.MouseInputEvent.Pre event) {
        if (!(event.gui instanceof GuiChat) || !isVisible()) return;
        int button = Mouse.getEventButton();
        if (button < 0) return;
        if (!Mouse.getEventButtonState()) {
            ui.mouseReleased(button);
            return;
        }
        float y = event.gui.height - Mouse.getEventY() * event.gui.height / (float) mc.displayHeight;
        boolean onStrip = y >= top(event.gui.height) && y < top(event.gui.height) + HEIGHT;
        if (onStrip) {
            ui.mousePressed(button);
            event.setCanceled(true);
        } else {
            ui.clearFocus();
            if (button == 1 && ChatState.copy.isEnabled()) {
                IChatComponent line = lineAt(Mouse.getEventX(), Mouse.getEventY());
                if (line != null) ChatState.copy.copy(line);
            }
        }
    }

    @SubscribeEvent public void onKey(GuiScreenEvent.KeyboardInputEvent.Pre event) {
        if (!(event.gui instanceof GuiChat) || !ui.hasFocus()) return;
        if (Keyboard.getEventKeyState()) ui.keyTyped(Keyboard.getEventCharacter(), Keyboard.getEventKey());
        event.setCanceled(true);
    }

    /** The drawn line at a raw mouse position. Matches the layout in GuiNewChat.drawChat. */
    private IChatComponent lineAt(int mouseX, int mouseY) {
        GuiNewChat chat = mc.ingameGUI.getChatGUI();
        GuiNewChatAccessor access = (GuiNewChatAccessor) chat;
        int factor = new ScaledResolution(mc).getScaleFactor();
        float x = (mouseX / (float) factor - 2) / chat.getChatScale();
        float y = (mouseY / (float) factor - 28) / chat.getChatScale();
        if (x < 0 || y < 0 || x > chat.getChatWidth() / chat.getChatScale() + 4) return null;
        int row = (int) (y / mc.fontRendererObj.FONT_HEIGHT);
        int index = row + access.pulse$scroll();
        return row < chat.getLineCount() && index < access.pulse$drawn().size() ? access.pulse$drawn().get(index).getChatComponent() : null;
    }
}

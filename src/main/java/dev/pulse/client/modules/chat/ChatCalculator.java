package dev.pulse.client.modules.chat;

import dev.pulse.client.mixin.chat.GuiChatAccessor;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class ChatCalculator extends Module {
    private String result = "";

    public ChatCalculator() {
        super("chat_calculator", "Chat Calculator", "Type = and a sum into the chat to see the result, such as =3s+12 for three stacks and 12 items", Category.SOCIAL, "calculator");
    }

    /** What to show for a typed line; empty if it is not a sum. */
    static String answer(String typed) {
        if (!typed.startsWith("=")) return "";
        double value = Calculator.evaluate(typed.substring(1));
        return Double.isNaN(value) ? "" : "= " + Calculator.format(value);
    }

    public String result() { return result; }

    @SubscribeEvent public void onDraw(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!(event.gui instanceof GuiChat)) return;
        result = answer(((GuiChatAccessor) event.gui).pulse$input().getText());
        if (result.isEmpty()) return;
        Render2D.setPixelScale(new ScaledResolution(Minecraft.getMinecraft()).getScaleFactor());
        float width = Fonts.BOLD.width(result, 8) + 12;
        float x = event.gui.width - width - 2;
        float y = event.gui.height - 29;
        Render2D.rounded(x, y, width, 14, 4, 0xE0121219);
        Render2D.outline(x, y, width, 14, 4, 0.6f, Theme.primary());
        Fonts.BOLD.draw(result, x + 6, y + 2, 8, Theme.TEXT);
        GlStateManager.color(1, 1, 1, 1);
    }
}

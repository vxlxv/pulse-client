package dev.pulse.client.modules.screen;

import dev.pulse.client.event.ScreenEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.mixin.gameplay.PauseScreenAccessor;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class DisconnectConfirm extends Module {

    private final BooleanSetting singleplayer = add(new BooleanSetting("singleplayer", "In singleplayer", "", false));

    private Screen confirming;

    public DisconnectConfirm() {
        super("disconnect_confirm", "Disconnect Confirmation", "Asks for a second click before you leave a server", Category.UTILITY, "log-out");
    }

    @Override protected void onDisable() { confirming = null; }

    @SubscribeEvent public void onClick(ScreenEvent.Click event) {
        Button button = button(event.gui);
        if (event.pressed && event.button == 0 && button != null && button.isMouseOver(event.x, event.y) && ask(event.gui, button)) event.setCanceled(true);
    }

    @SubscribeEvent public void onKey(ScreenEvent.Key event) {
        Button button = button(event.gui);
        if (event.input.isSelection() && button != null && button.isFocused() && ask(event.gui, button)) event.setCanceled(true);
    }

    private static Button button(Screen screen) { return screen instanceof PauseScreen ? ((PauseScreenAccessor) screen).pulse$disconnect() : null; }

    /** @return true if this click only asked */
    private boolean ask(Screen screen, Button button) {
        if (confirming == screen || !button.active || Minecraft.getInstance().isLocalServer() && !singleplayer.on()) return false;
        confirming = screen;
        button.setMessage(Component.literal("Click again to leave").withStyle(ChatFormatting.RED));
        return true;
    }
}

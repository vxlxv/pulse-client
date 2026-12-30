package dev.pulse.client.modules.screen;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class DisconnectConfirm extends Module {
    private static final int DISCONNECT = 1;

    private final BooleanSetting singleplayer = add(new BooleanSetting("singleplayer", "In singleplayer", "", false));

    private GuiScreen confirming;

    public DisconnectConfirm() {
        super("disconnect_confirm", "Disconnect Confirmation", "Asks for a second click before you leave a server", Category.UTILITY, "log-out");
    }

    @Override protected void onDisable() { confirming = null; }

    @SubscribeEvent public void onButton(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (!(event.gui instanceof GuiIngameMenu) || event.button.id != DISCONNECT) return;
        if (confirming == event.gui || Minecraft.getMinecraft().isSingleplayer() && !singleplayer.on()) return;
        confirming = event.gui;
        event.button.displayString = EnumChatFormatting.RED + "Click again to leave";
        event.setCanceled(true);
    }
}

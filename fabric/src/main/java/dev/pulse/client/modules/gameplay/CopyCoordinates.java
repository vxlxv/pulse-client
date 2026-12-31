package dev.pulse.client.modules.gameplay;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.service.Texts;
import dev.pulse.client.setting.ModeSetting;
import net.minecraft.client.Minecraft;

public final class CopyCoordinates extends Module {
    private final ModeSetting format = add(new ModeSetting("format", "Format", "", "100 64 -200", "X: 100, Y: 64, Z: -200", "/tp 100 64 -200"));

    public CopyCoordinates() {
        super("copy_coordinates", "Copy Coordinates", "Its key copies your position, for example to send it to a friend", Category.UTILITY, "clipboard-copy");
    }

    static String text(String format, int x, int y, int z) {
        if (format.startsWith("X")) return "X: " + x + ", Y: " + y + ", Z: " + z;
        return (format.startsWith("/") ? "/tp " : "") + x + " " + y + " " + z;
    }

    @Override public void onBindPressed() {
        Minecraft mc = Minecraft.getInstance();
        if (!isEnabled() || mc.player == null) return;
        String text = text(format.get(), (int) Math.floor(mc.player.getX()), (int) Math.floor(mc.player.getY()), (int) Math.floor(mc.player.getZ()));
        Texts.copy(text);
        PulseClient.notifications().success("Coordinates copied", Privacy.get().hideCoordinates() ? "" : text);
    }
}

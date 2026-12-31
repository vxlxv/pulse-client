package dev.pulse.client.input;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import org.lwjgl.sdl.SDLMouse;

/** Buttons are numbered as in all versions of Pulse: 0 left, 1 right, 2 middle, then the others. SDL counts from 1 and swaps right and middle. */
public final class Mouse {
    private static final int LAST = 7;

    private Mouse() { }

    public static int fromGame(int button) { return button == 2 ? 2 : button == 3 ? 1 : button - 1; }

    public static int toGame(int button) { return button == 1 ? 3 : button == 2 ? 2 : button + 1; }

    public static boolean isButtonDown(int button) {
        return button >= 0 && button <= LAST && (SDLMouse.SDL_GetMouseState(null, null) & 1 << toGame(button) - 1) != 0;
    }

    /** Position in physical pixels from the top left. */
    public static float x() {
        Minecraft mc = Minecraft.getInstance();
        Window window = mc.getWindow();
        return (float) (mc.mouseHandler.getScaledXPos(window) * window.getWidth() / window.getGuiScaledWidth());
    }

    public static float y() {
        Minecraft mc = Minecraft.getInstance();
        Window window = mc.getWindow();
        return (float) (mc.mouseHandler.getScaledYPos(window) * window.getHeight() / window.getGuiScaledHeight());
    }
}

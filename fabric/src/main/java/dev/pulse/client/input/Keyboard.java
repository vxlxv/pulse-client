package dev.pulse.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** Key codes are those of GLFW. */
public final class Keyboard {
    public static final int KEY_NONE = 0;
    public static final int KEY_ESCAPE = GLFW.GLFW_KEY_ESCAPE;
    public static final int KEY_BACK = GLFW.GLFW_KEY_BACKSPACE;
    public static final int KEY_DELETE = GLFW.GLFW_KEY_DELETE;
    public static final int KEY_LEFT = GLFW.GLFW_KEY_LEFT;
    public static final int KEY_RIGHT = GLFW.GLFW_KEY_RIGHT;
    public static final int KEY_HOME = GLFW.GLFW_KEY_HOME;
    public static final int KEY_END = GLFW.GLFW_KEY_END;
    public static final int KEY_RETURN = GLFW.GLFW_KEY_ENTER;
    public static final int KEY_NUMPADENTER = GLFW.GLFW_KEY_KP_ENTER;
    public static final int KEY_RSHIFT = GLFW.GLFW_KEY_RIGHT_SHIFT;
    public static final int KEY_LMENU = GLFW.GLFW_KEY_LEFT_ALT;
    public static final int KEY_A = GLFW.GLFW_KEY_A;
    public static final int KEY_C = GLFW.GLFW_KEY_C;
    public static final int KEY_F = GLFW.GLFW_KEY_F;
    public static final int KEY_R = GLFW.GLFW_KEY_R;
    public static final int KEY_V = GLFW.GLFW_KEY_V;

    private Keyboard() { }

    public static boolean isKeyDown(int key) { return key > 0 && InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), key); }

    public static boolean isShiftDown() { return isKeyDown(GLFW.GLFW_KEY_LEFT_SHIFT) || isKeyDown(GLFW.GLFW_KEY_RIGHT_SHIFT); }

    public static boolean isCtrlDown() { return isKeyDown(GLFW.GLFW_KEY_LEFT_CONTROL) || isKeyDown(GLFW.GLFW_KEY_RIGHT_CONTROL); }
}

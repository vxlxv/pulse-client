package dev.pulse.client.input;

import com.mojang.blaze3d.platform.InputConstants;

/** Key codes are the scancodes of SDL, which name places on the keyboard and not letters. */
public final class Keyboard {
    public static final int KEY_NONE = 0;
    public static final int KEY_ESCAPE = InputConstants.KEY_ESCAPE;
    public static final int KEY_BACK = InputConstants.KEY_BACKSPACE;
    public static final int KEY_DELETE = InputConstants.KEY_DELETE;
    public static final int KEY_LEFT = InputConstants.KEY_LEFT;
    public static final int KEY_RIGHT = InputConstants.KEY_RIGHT;
    public static final int KEY_HOME = InputConstants.KEY_HOME;
    public static final int KEY_END = InputConstants.KEY_END;
    public static final int KEY_RETURN = InputConstants.KEY_RETURN;
    public static final int KEY_NUMPADENTER = InputConstants.KEY_NUMPADENTER;
    public static final int KEY_RSHIFT = InputConstants.KEY_RSHIFT;
    public static final int KEY_LMENU = InputConstants.KEY_LALT;
    public static final int KEY_A = InputConstants.KEY_A;
    public static final int KEY_C = InputConstants.KEY_C;
    public static final int KEY_F = InputConstants.KEY_F;
    public static final int KEY_R = InputConstants.KEY_R;
    public static final int KEY_V = InputConstants.KEY_V;

    private Keyboard() { }

    public static boolean isKeyDown(int key) { return key > 0 && InputConstants.isKeyDown(key); }

    public static boolean isShiftDown() { return isKeyDown(InputConstants.KEY_LSHIFT) || isKeyDown(InputConstants.KEY_RSHIFT); }

    public static boolean isCtrlDown() { return isKeyDown(InputConstants.KEY_LCONTROL) || isKeyDown(InputConstants.KEY_RCONTROL); }
}

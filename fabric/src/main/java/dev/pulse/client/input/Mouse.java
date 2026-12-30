package dev.pulse.client.input;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class Mouse {
    private Mouse() { }

    public static boolean isButtonDown(int button) {
        return button >= 0 && button <= GLFW.GLFW_MOUSE_BUTTON_LAST && GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().handle(), button) == GLFW.GLFW_PRESS;
    }

    /** Position in physical pixels from the top left. */
    public static float x() {
        Minecraft mc = Minecraft.getInstance();
        return (float) (mc.mouseHandler.xpos() * mc.getWindow().getWidth() / mc.getWindow().getScreenWidth());
    }

    public static float y() {
        Minecraft mc = Minecraft.getInstance();
        return (float) (mc.mouseHandler.ypos() * mc.getWindow().getHeight() / mc.getWindow().getScreenHeight());
    }
}

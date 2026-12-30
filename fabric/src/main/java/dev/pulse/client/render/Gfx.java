package dev.pulse.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.world.item.ItemStack;

/** The GUI frame that is being collected. The game draws it later, in the order things overlap. */
public final class Gfx {
    private static GuiGraphics graphics;

    private Gfx() { }

    /** Runs drawing code against a frame. Calls may be nested. */
    public static void with(GuiGraphics frame, Runnable drawing) {
        GuiGraphics outer = graphics;
        graphics = frame;
        try {
            drawing.run();
        } finally {
            graphics = outer;
        }
    }

    public static GuiGraphics graphics() { return graphics; }

    public static void push() { graphics.pose().pushMatrix(); }
    public static void pop() { graphics.pose().popMatrix(); }
    public static void translate(double x, double y) { graphics.pose().translate((float) x, (float) y); }
    public static void scale(double x, double y) { graphics.pose().scale((float) x, (float) y); }
    public static void rotate(double degrees) { graphics.pose().rotate((float) Math.toRadians(degrees)); }

    /** Text in Minecraft's font with a shadow; formatting codes work. */
    public static void string(String text, float x, float y, int argb) {
        push();
        translate(x, y);
        graphics.drawString(Minecraft.getInstance().font, text, 0, 0, argb, true);
        pop();
    }

    public static void item(ItemStack stack, float x, float y, boolean decorations) {
        push();
        translate(x, y);
        graphics.renderItem(stack, 0, 0);
        if (decorations) graphics.renderItemDecorations(Minecraft.getInstance().font, stack, 0, 0);
        pop();
    }

    static void submit(GuiElementRenderState element) { state().submitGuiElement(element); }

    static ScreenRectangle scissor() { return graphics.scissorStack.peek(); }

    private static GuiRenderState state() { return ((StateAccess) graphics).pulse$state(); }

    /** Implemented on GuiGraphics by a mixin. */
    public interface StateAccess {
        GuiRenderState pulse$state();
    }
}

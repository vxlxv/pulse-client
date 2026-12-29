package dev.pulse.client.ui;

import dev.pulse.client.PulseClient;
import dev.pulse.client.render.Render2D;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;

/**
 * Base of all Pulse screens. Draws on a virtual canvas of at least 640x360 units, so layouts are identical at every
 * resolution and GUI scale.
 */
public abstract class PulseScreen extends GuiScreen {
    private static final float MIN_W = 640;
    private static final float MIN_H = 360;

    protected final Ui ui = new Ui();
    protected final GuiScreen parent;
    private long lastFrame;

    protected PulseScreen(GuiScreen parent) { this.parent = parent; }

    /** Draws one frame; w and h are the canvas size. */
    protected abstract void draw(float w, float h, float partialTicks);

    /** Physical pixels per canvas unit. */
    protected float canvasScale() {
        float fit = Math.min(mc.displayWidth / MIN_W, mc.displayHeight / MIN_H);
        return Math.max(0.5f, Math.min(fit, fit * PulseClient.settings().uiScale.asFloat() * 0.92f));
    }

    @Override public void initGui() { Keyboard.enableRepeatEvents(true); }

    @Override public void onGuiClosed() { Keyboard.enableRepeatEvents(false); }

    @Override public final void drawScreen(int ignoredX, int ignoredY, float partialTicks) {
        float scale = canvasScale();
        float w = mc.displayWidth / scale;
        float h = mc.displayHeight / scale;
        long now = System.nanoTime();
        float delta = lastFrame == 0 ? 0 : Math.min(0.1f, (now - lastFrame) / 1.0e9f);
        lastFrame = now;
        float relative = scale / new ScaledResolution(mc).getScaleFactor();
        GlStateManager.pushMatrix();
        GlStateManager.scale(relative, relative, 1);
        Render2D.setPixelScale(scale);
        ui.setCanvasHeight(h);
        ui.begin(Mouse.getX() / scale, (mc.displayHeight - Mouse.getY()) / scale, delta, Mouse.isButtonDown(0));
        try {
            draw(w, h, partialTicks);
            ui.end(w, h);
        } finally {
            Render2D.resetClip();
            GlStateManager.popMatrix();
            GlStateManager.color(1, 1, 1, 1);
        }
    }

    @Override public void handleMouseInput() throws IOException {
        int button = Mouse.getEventButton();
        if (button >= 0) {
            if (Mouse.getEventButtonState()) ui.mousePressed(button);
            else ui.mouseReleased(button);
        }
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) ui.scrolled(wheel / 120f);
    }

    @Override protected void keyTyped(char character, int code) throws IOException {
        if (ui.keyTyped(character, code)) return;
        if (code == Keyboard.KEY_ESCAPE) close();
    }

    protected void close() { mc.displayGuiScreen(parent); }

    @Override public boolean doesGuiPauseGame() { return false; }
}

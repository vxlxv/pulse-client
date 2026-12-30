package dev.pulse.client.ui;

import dev.pulse.client.PulseClient;
import dev.pulse.client.input.Keyboard;
import dev.pulse.client.input.Mouse;
import dev.pulse.client.render.Gfx;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.ScaledResolution;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Base of all Pulse screens. Draws on a virtual canvas of at least 640x360 units, so layouts are identical at every
 * resolution and GUI scale.
 */
public abstract class PulseScreen extends Screen {
    private static final float MIN_W = 640;
    private static final float MIN_H = 360;

    protected final Ui ui = new Ui();
    protected final Minecraft mc = Minecraft.getInstance();
    protected final Screen parent;
    private long lastFrame;

    protected PulseScreen(Screen parent) {
        super(Component.literal("Pulse Client"));
        this.parent = parent;
    }

    /** Draws one frame; w and h are the canvas size. */
    protected abstract void draw(float w, float h, float partialTicks);

    /** Physical pixels per canvas unit. */
    protected float canvasScale() {
        float fit = Math.min(mc.getWindow().getWidth() / MIN_W, mc.getWindow().getHeight() / MIN_H);
        return Math.max(0.5f, Math.min(fit, fit * PulseClient.settings().uiScale.asFloat() * 0.92f));
    }

    /** The screen paints its own background. */
    @Override public final void renderBackground(GuiGraphics graphics, int ignoredX, int ignoredY, float partialTicks) { }

    @Override public final void render(GuiGraphics graphics, int ignoredX, int ignoredY, float partialTicks) { Gfx.with(graphics, () -> drawFrame(partialTicks)); }

    private void drawFrame(float partialTicks) {
        float scale = canvasScale();
        float w = mc.getWindow().getWidth() / scale;
        float h = mc.getWindow().getHeight() / scale;
        long now = System.nanoTime();
        float delta = lastFrame == 0 ? 0 : Math.min(0.1f, (now - lastFrame) / 1.0e9f);
        lastFrame = now;
        float relative = scale / new ScaledResolution().getScaleFactor();
        Gfx.push();
        Gfx.scale(relative, relative);
        Render2D.setPixelScale(scale);
        ui.setCanvasHeight(h);
        ui.begin(Mouse.x() / scale, Mouse.y() / scale, delta, Mouse.isButtonDown(0));
        try {
            draw(w, h, partialTicks);
            ui.end(w, h);
        } finally {
            Render2D.resetClip();
            Gfx.pop();
        }
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        ui.mousePressed(event.button());
        return true;
    }

    @Override public boolean mouseReleased(MouseButtonEvent event) {
        ui.mouseReleased(event.button());
        return true;
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        ui.scrolled((float) vertical);
        return true;
    }

    @Override public boolean keyPressed(KeyEvent event) {
        if (!ui.keyTyped('\0', event.key()) && event.key() == Keyboard.KEY_ESCAPE) close();
        return true;
    }

    @Override public boolean charTyped(CharacterEvent event) {
        if (Character.isBmpCodePoint(event.codepoint())) ui.keyTyped((char) event.codepoint(), Keyboard.KEY_NONE);
        return true;
    }

    protected void close() { mc.setScreen(parent); }

    @Override public boolean isPauseScreen() { return false; }
}

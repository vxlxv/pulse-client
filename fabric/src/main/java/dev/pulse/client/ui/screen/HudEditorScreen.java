package dev.pulse.client.ui.screen;

import dev.pulse.client.PulseClient;
import dev.pulse.client.hud.HudLayouts;
import dev.pulse.client.hud.HudModule;
import dev.pulse.client.input.Keyboard;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Gfx;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.ScaledResolution;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.SampleItems;
import dev.pulse.client.setting.Setting;
import dev.pulse.client.ui.PulseScreen;
import dev.pulse.client.ui.Ui;
import net.minecraft.client.gui.screens.Screen;

import java.util.ArrayList;
import java.util.List;

/** Drag, scale and restyle HUD elements. Elements are drawn at their real in-game size. */
public final class HudEditorScreen extends PulseScreen {
    private static final float SNAP = 4;

    private HudModule selected;
    private HudModule dragging;
    private boolean resizing;
    private float grabX, grabY, startScale, startDistance;
    private float guideX = -1, guideY = -1;
    private boolean showLayouts;
    private String layoutName = "";

    public HudEditorScreen(Screen parent) {
        super(parent);
        SampleItems.prepare();
    }

    @Override protected void draw(float w, float h, float partialTicks) {
        if (mc.level == null) Render2D.backdrop(w, h, 0);
        else Render2D.rect(0, 0, w, h, 0x66060609);

        // HUD elements live in vanilla GUI units; convert between those and this canvas.
        ScaledResolution resolution = new ScaledResolution();
        float guiScale = resolution.getScaleFactor();
        float unit = guiScale / canvasScale();
        float sw = (float) resolution.getScaledWidth_double();
        float sh = (float) resolution.getScaledHeight_double();
        float mx = ui.mouseX() / unit;
        float my = ui.mouseY() / unit;

        boolean overPanel = selected != null && ui.hovered(w - 212, 34, 204, h - 42) || ui.hovered(w / 2 - 170, 6, 340, 24)
                || showLayouts && ui.hovered(8, 34, 190, layoutsHeight());
        List<HudModule> elements = elements();
        HudModule hovered = null;
        if (!overPanel) for (HudModule element : elements) {
            if (inside(element, mx, my, sw, sh)) hovered = element;
        }
        handleMouse(elements, hovered, overPanel, mx, my, sw, sh);

        Gfx.push();
        Gfx.scale(unit, unit);
        for (HudModule element : elements) element.render(sw, sh, guiScale, partialTicks, true);
        Gfx.pop();
        Render2D.setPixelScale(canvasScale());

        for (HudModule element : elements) {
            float ex = element.x(sw, true) * unit;
            float ey = element.y(sh, true) * unit;
            float ew = element.width(true) * element.scale.asFloat() * unit;
            float eh = element.height(true) * element.scale.asFloat() * unit;
            boolean strong = element == selected || element == hovered;
            Render2D.outline(ex - 1, ey - 1, ew + 2, eh + 2, 4, 0.8f, strong ? Theme.primary() : 0x40FFFFFF);
            if (element == selected) Render2D.circle(ex + ew, ey + eh, 3, Theme.secondary());
            if (element == hovered && element != selected) ui.tooltip(element.name());
        }
        if (guideX >= 0) Render2D.rect(guideX * unit, 0, 0.6f, h, Colors.alpha(Theme.secondary(), 0.8));
        if (guideY >= 0) Render2D.rect(0, guideY * unit, w, 0.6f, Colors.alpha(Theme.secondary(), 0.8));

        toolbar(w, elements.isEmpty());
        if (showLayouts) layouts(8, 34, 190, layoutsHeight());
        if (selected != null) panel(w - 212, 34, 204, h - 42);
    }

    private static List<HudModule> elements() {
        List<HudModule> result = new ArrayList<>();
        for (Module module : PulseClient.modules().all()) {
            if (module instanceof HudModule && module.isEnabled()) result.add((HudModule) module);
        }
        return result;
    }

    private static boolean inside(HudModule e, float mx, float my, float sw, float sh) {
        float x = e.x(sw, true);
        float y = e.y(sh, true);
        return mx >= x && my >= y && mx < x + e.width(true) * e.scale.asFloat() && my < y + e.height(true) * e.scale.asFloat();
    }

    private void handleMouse(List<HudModule> elements, HudModule hovered, boolean overPanel, float mx, float my, float sw, float sh) {
        guideX = guideY = -1;
        if (!ui.isMouseDown()) {
            dragging = null;
            resizing = false;
        }
        if (ui.isPressed() && !overPanel) {
            if (selected != null && nearCorner(selected, mx, my, sw, sh)) {
                resizing = true;
                startScale = selected.scale.asFloat();
                startDistance = Math.max(4, mx - selected.x(sw, true));
            } else if (hovered != null) {
                ui.closePopup();
                selected = dragging = hovered;
                grabX = mx - hovered.x(sw, true);
                grabY = my - hovered.y(sh, true);
            } else {
                selected = null;
            }
        }
        if (resizing && selected != null) {
            float left = selected.x(sw, true);
            float top = selected.y(sh, true);
            selected.scale.set((double) (startScale * Math.max(0.1f, mx - left) / startDistance));
            selected.moveTo(left, top, sw, sh);
        } else if (dragging != null) {
            float w = dragging.width(true) * dragging.scale.asFloat();
            float h = dragging.height(true) * dragging.scale.asFloat();
            float x = mx - grabX;
            float y = my - grabY;
            if (!Keyboard.isShiftDown()) {
                float[] snapX = snap(x, w, sw, elements, true, sh);
                float[] snapY = snap(y, h, sh, elements, false, sw);
                x = snapX[0];
                guideX = snapX[1];
                y = snapY[0];
                guideY = snapY[1];
            }
            dragging.moveTo(Math.max(0, Math.min(sw - w, x)), Math.max(0, Math.min(sh - h, y)), sw, sh);
        }
    }

    private static boolean nearCorner(HudModule e, float mx, float my, float sw, float sh) {
        float cx = e.x(sw, true) + e.width(true) * e.scale.asFloat();
        float cy = e.y(sh, true) + e.height(true) * e.scale.asFloat();
        return Math.abs(mx - cx) < 5 && Math.abs(my - cy) < 5;
    }

    /** Snaps an edge or the centre to the screen and to other elements. Returns {position, guide or -1}. */
    private float[] snap(float position, float size, float screen, List<HudModule> elements, boolean horizontal, float otherScreen) {
        List<Float> targets = new ArrayList<>();
        targets.add(2f);
        targets.add(screen / 2);
        targets.add(screen - 2);
        for (HudModule e : elements) {
            if (e == dragging) continue;
            float start = horizontal ? e.x(screen, true) : e.y(screen, true);
            float extent = (horizontal ? e.width(true) : e.height(true)) * e.scale.asFloat();
            targets.add(start);
            targets.add(start + extent);
        }
        float best = SNAP;
        float[] result = {position, -1};
        for (float target : targets) {
            for (float edge : new float[] {0, size / 2, size}) {
                float distance = Math.abs(position + edge - target);
                if (distance < best) {
                    best = distance;
                    result = new float[] {target - edge, target};
                }
            }
        }
        return result;
    }

    private void toolbar(float w, boolean empty) {
        float x = w / 2 - 170;
        Render2D.rounded(x, 6, 340, 24, 8, Theme.PANEL);
        Render2D.outline(x, 6, 340, 24, 8, 0.6f, Theme.BORDER);
        if (ui.button("layouts", "Layouts", "layers", x + 214, 9, 62, 18, Ui.Style.SECONDARY)) showLayouts = !showLayouts;
        Fonts.REGULAR.draw(empty ? "Enable a HUD mod first" : "Drag to move \u00b7 corner to resize \u00b7 Shift: no snapping", x + 10, 13, 7.5f, Theme.TEXT_MUTED);
        if (ui.button("done", "Done", "check", x + 280, 9, 56, 18, Ui.Style.PRIMARY)) close();
    }

    private static float layoutsHeight() { return 58 + Math.max(1, Math.min(8, PulseClient.layouts().names().size())) * 22; }

    private void layouts(float x, float y, float w, float h) {
        HudLayouts layouts = PulseClient.layouts();
        Render2D.shadow(x, y, w, h, 8, 12, 0x90000000);
        Render2D.rounded(x, y, w, h, 8, Theme.PANEL);
        Render2D.outline(x, y, w, h, 8, 0.6f, Theme.BORDER);
        Fonts.BOLD.draw("Layouts", x + 10, y + 8, 9, Theme.TEXT);
        layoutName = ui.textField("layout.name", layoutName, "Save current as\u2026", null, 32, x + 8, y + 25, w - 62, 18);
        if ((ui.button("layout.save", "Save", null, x + w - 48, y + 25, 40, 18, Ui.Style.PRIMARY) || ui.submitted("layout.name")) && !layoutName.isEmpty()) {
            if (layouts.save(layoutName.trim())) layoutName = "";
            else PulseClient.notifications().error("Layout not saved", "Use letters, digits, spaces, - or _");
        }
        float top = y + 49;
        float listH = h - 54;
        float start = ui.beginScroll("layouts", x + 4, top, w - 8, listH);
        float ly = start;
        if (layouts.names().isEmpty()) Fonts.REGULAR.draw("No layouts saved yet", x + 10, ly + 6, 7.5f, Theme.TEXT_FAINT);
        for (String name : layouts.names()) {
            boolean active = name.equals(layouts.current());
            Fonts.MEDIUM.draw(Fonts.MEDIUM.trim(name, 8, w - 96), x + 10, ly + 5, 8, active ? Theme.secondary() : Theme.TEXT);
            if (ui.button("layout.use:" + name, "Load", null, x + w - 84, ly + 2, 40, 17, Ui.Style.SECONDARY)) {
                selected = null;
                layouts.apply(name);
            }
            if (ui.iconButton("layout.write:" + name, "save", "Overwrite with the current layout", x + w - 42, ly + 3, 15, Theme.TEXT_MUTED)) layouts.save(name);
            if (ui.iconButton("layout.del:" + name, "trash-2", "Delete layout", x + w - 25, ly + 3, 15, Theme.DANGER)) layouts.delete(name);
            ly += 22;
        }
        ui.endScroll("layouts", x + 4, top, w - 8, listH, ly - start);
    }

    private void panel(float x, float y, float w, float h) {
        Render2D.shadow(x, y, w, h, 8, 12, 0x90000000);
        Render2D.rounded(x, y, w, h, 8, Theme.PANEL);
        Render2D.outline(x, y, w, h, 8, 0.6f, Theme.BORDER);
        Fonts.BOLD.draw(Fonts.BOLD.trim(selected.name(), 9, w - 70), x + 10, y + 9, 9, Theme.TEXT);
        boolean reset = ui.iconButton("el.reset", "rotate-ccw", "Reset this element", x + w - 54, y + 8, 14, Theme.TEXT_MUTED);
        boolean hide = ui.iconButton("el.hide", "eye-off", "Disable this element", x + w - 37, y + 8, 14, Theme.TEXT_MUTED);
        boolean close = ui.iconButton("el.close", "x", "Close", x + w - 20, y + 8, 14, Theme.TEXT_MUTED);
        float top = y + 28;
        float start = ui.beginScroll("el", x + 4, top, w - 6, h - 33);
        float sy = start;
        for (Setting<?> setting : selected.settings()) {
            if (setting.isVisible()) sy += ui.setting(selected.id(), setting, x + 10, sy, w - 24);
        }
        ui.endScroll("el", x + 4, top, w - 6, h - 33, sy - start + 4);
        if (reset) {
            selected.resetToDefaults();
            selected.setEnabled(true);
        }
        if (hide) selected.setEnabled(false);
        if (hide || close) selected = null;
    }

    @Override public void removed() {
        super.removed();
        PulseClient.config().saveNow();
    }
}

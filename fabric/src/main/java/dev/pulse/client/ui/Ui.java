package dev.pulse.client.ui;

import dev.pulse.client.PulseClient;
import dev.pulse.client.input.Keyboard;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Keybinds;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.KeySetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import dev.pulse.client.setting.Setting;
import dev.pulse.client.setting.TextSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.StringUtil;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Immediate-mode widgets: call them every frame from a draw method; they draw themselves and return interactions.
 * Every widget needs an id that is unique within its screen.
 */
public final class Ui {
    public enum Style { PRIMARY, SECONDARY, GHOST, DANGER }

    private static final class KeyPress {
        final char character;
        final int code;
        KeyPress(char character, int code) {
            this.character = character;
            this.code = code;
        }
    }

    private final Map<String, Float> animations = new HashMap<>();
    private final Map<String, Float> scrolls = new HashMap<>();
    private final List<KeyPress> keys = new ArrayList<>();
    private final List<float[]> clipStack = new ArrayList<>();

    private float mouseX, mouseY, delta;
    private boolean pressed, rightPressed, released, down;
    private float wheel;
    private String active;
    private String focused;
    private int caret;
    private KeySetting capturing;
    private String popupId;
    private float[] popupRect;
    private Runnable popup;
    private boolean insidePopup;
    private String tooltip;

    // --- frame lifecycle, driven by PulseScreen or by an overlay on a vanilla screen ---

    public void begin(float mouseX, float mouseY, float delta, boolean down) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.delta = delta;
        this.down = down;
        popup = null;
        tooltip = null;
        clipStack.clear();
    }

    public void end(float canvasW, float canvasH) {
        if (popup != null) {
            insidePopup = true;
            popup.run();
            insidePopup = false;
            if (pressed && popupRect != null && !contains(popupRect)) closePopup();
        } else {
            popupId = null;
            popupRect = null;
        }
        if (tooltip != null) drawTooltip(canvasW, canvasH);
        if (pressed && focused != null && !focusClaimed) focused = null;
        focusClaimed = false;
        if (!down) active = null;
        pressed = rightPressed = released = false;
        wheel = 0;
        keys.clear();
    }

    private boolean focusClaimed;

    public void mousePressed(int button) {
        if (capturing != null) {
            if (button > 1) capturing.set(button - 100);
            capturing = null;
            return;
        }
        if (button == 0) pressed = true;
        if (button == 1) rightPressed = true;
    }

    public void mouseReleased(int button) { if (button == 0) released = true; }

    void scrolled(float amount) { wheel += amount; }

    /** Returns true when the key was consumed and must not close the screen. */
    public boolean keyTyped(char character, int code) {
        if (capturing != null) {
            if (code == Keyboard.KEY_BACK || code == Keyboard.KEY_DELETE) capturing.unbind();
            else if (code != Keyboard.KEY_ESCAPE) capturing.set(code);
            capturing = null;
            return true;
        }
        if (code == Keyboard.KEY_ESCAPE) {
            if (popupId != null) {
                closePopup();
                return true;
            }
            if (focused != null) {
                focused = null;
                return true;
            }
            return false;
        }
        keys.add(new KeyPress(character, code));
        return focused != null;
    }

    // --- interaction primitives ---

    public float mouseX() { return mouseX; }
    public float mouseY() { return mouseY; }
    public boolean isMouseDown() { return down; }
    /** Left button went down this frame. Combine with {@link #hovered}. */
    public boolean isPressed() { return pressed; }
    public boolean isRightPressed() { return rightPressed; }
    public boolean isReleased() { return released; }

    public boolean hovered(float x, float y, float w, float h) {
        if (popupId != null && !insidePopup) return false;
        if (!inside(x, y, w, h)) return false;
        if (!insidePopup && !clipStack.isEmpty()) {
            float[] clip = clipStack.get(clipStack.size() - 1);
            return inside(clip[0], clip[1], clip[2], clip[3]);
        }
        return true;
    }

    public boolean clicked(float x, float y, float w, float h) { return pressed && hovered(x, y, w, h); }

    private boolean inside(float x, float y, float w, float h) { return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h; }
    private boolean contains(float[] r) { return inside(r[0], r[1], r[2], r[3]); }

    /** Eases a named value towards a target and returns it. */
    public float animate(String id, float target, float speed) {
        Float current = animations.get(id);
        if (current == null || !PulseClient.settings().animations.on()) current = target;
        float next = current + (target - current) * (1 - (float) Math.exp(-speed * delta));
        if (Math.abs(target - next) < 0.001f) next = target;
        animations.put(id, next);
        return next;
    }

    /** Presets an animation, e.g. to make something slide in when it first appears. */
    public void setAnimation(String id, float value) { animations.put(id, value); }

    public void tooltip(String text) { if (!text.isEmpty()) tooltip = text; }

    public boolean hasFocus() { return focused != null; }
    public void clearFocus() { focused = null; }
    public boolean isFocused(String id) { return id.equals(focused); }
    public void focus(String id) { focused = id; caret = Integer.MAX_VALUE; }

    // --- layout ---

    public void clip(float x, float y, float w, float h) {
        Render2D.pushClip(x, y, w, h);
        float[] next = {x, y, w, h};
        if (!clipStack.isEmpty()) {
            float[] o = clipStack.get(clipStack.size() - 1);
            float x1 = Math.max(x, o[0]);
            float y1 = Math.max(y, o[1]);
            next = new float[] {x1, y1, Math.min(x + w, o[0] + o[2]) - x1, Math.min(y + h, o[1] + o[3]) - y1};
        }
        clipStack.add(next);
    }

    public void endClip() {
        Render2D.popClip();
        clipStack.remove(clipStack.size() - 1);
    }

    /** Starts a scrolling region and returns the y at which content starts. Close with {@link #endScroll}. */
    public float beginScroll(String id, float x, float y, float w, float h) {
        clip(x, y, w, h);
        return y - animate("scroll:" + id, scrolls.getOrDefault(id, 0f), 18);
    }

    /** @param contentHeight total height of what was drawn since beginScroll */
    public void endScroll(String id, float x, float y, float w, float h, float contentHeight) {
        float max = Math.max(0, contentHeight - h);
        float target = scrolls.getOrDefault(id, 0f);
        if (wheel != 0 && hovered(x, y, w, h)) {
            target -= wheel * 34;
            wheel = 0;
        }
        if (max > 0) {
            float barH = Math.max(18, h * h / contentHeight);
            float barX = x + w - 3;
            if (pressed && hovered(barX - 3, y, 6, h)) active = "bar:" + id;
            boolean dragging = ("bar:" + id).equals(active);
            if (dragging) target = (mouseY - y - barH / 2) / (h - barH) * max;
            target = Math.max(0, Math.min(max, target));
            float shown = animations.getOrDefault("scroll:" + id, 0f);
            Render2D.rounded(barX, y + shown / max * (h - barH), 2, barH, 1, dragging ? Theme.primary() : 0x33FFFFFF);
        } else {
            target = 0;
        }
        scrolls.put(id, target);
        endClip();
    }

    public void resetScroll(String id) {
        scrolls.put(id, 0f);
        animations.put("scroll:" + id, 0f);
    }

    // --- widgets ---

    public boolean button(String id, String label, String icon, float x, float y, float w, float h, Style style) {
        boolean hover = hovered(x, y, w, h);
        float t = animate("btn:" + id, hover ? 1 : 0, 14);
        int text = Theme.TEXT;
        switch (style) {
            case PRIMARY:
                Render2D.shadow(x, y, w, h, 6, 7, Colors.alpha(Theme.primary(), 0.25 + 0.3 * t));
                Render2D.horizontalGradient(x, y, w, h, 6, Colors.mix(Theme.button(Theme.primaryShade(0xFF7A48F5)), Theme.primaryShade(0xFF9268FF), t), Colors.mix(Theme.button(Theme.secondaryShade(0xFF16B5CF)), Theme.secondaryShade(0xFF33DDF4), t));
                break;
            case SECONDARY:
                Render2D.rounded(x, y, w, h, 6, Colors.mix(Theme.SURFACE, Theme.SURFACE_HOVER, t));
                Render2D.outline(x, y, w, h, 6, 0.6f, Colors.mix(Theme.BORDER, Colors.withAlpha(Theme.primary(), 0x90), t));
                break;
            case DANGER:
                Render2D.rounded(x, y, w, h, 6, Colors.alpha(Theme.DANGER, 0.14 + 0.16 * t));
                text = Theme.DANGER;
                break;
            default:
                Render2D.rounded(x, y, w, h, 6, Colors.alpha(0xFFFFFFFF, 0.07 * t));
                text = Colors.mix(Theme.TEXT_MUTED, Theme.TEXT, t);
        }
        float size = 8;
        float iconSize = 9;
        boolean hasIcon = icon != null && !icon.isEmpty();
        boolean hasLabel = label != null && !label.isEmpty();
        float content = (hasIcon ? iconSize : 0) + (hasIcon && hasLabel ? 5 : 0) + (hasLabel ? Fonts.MEDIUM.width(label, size) : 0);
        float cx = x + (w - content) / 2;
        if (hasIcon) {
            Fonts.icon(icon, cx, y + (h - iconSize) / 2, iconSize, text);
            cx += iconSize + 5;
        }
        if (hasLabel) Fonts.MEDIUM.draw(label, cx, y + (h - Fonts.MEDIUM.height(size)) / 2, size, text);
        return hover && pressed;
    }

    public boolean iconButton(String id, String icon, String tip, float x, float y, float size, int color) {
        boolean hover = hovered(x, y, size, size);
        float t = animate("ico:" + id, hover ? 1 : 0, 14);
        Render2D.rounded(x, y, size, size, 5, Colors.alpha(0xFFFFFFFF, 0.09 * t));
        float glyph = size * 0.6f;
        Fonts.icon(icon, x + (size - glyph) / 2, y + (size - glyph) / 2, glyph, Colors.mix(color, Theme.TEXT, t * 0.6));
        if (hover) tooltip(tip);
        return hover && pressed;
    }

    /** Draws a 22x12 switch; returns true when it was clicked. The caller changes the state. */
    public boolean toggle(String id, boolean on, float x, float y) {
        float t = animate("tgl:" + id, on ? 1 : 0, 16);
        Render2D.rounded(x, y, 22, 12, 6, 0xFF32323F);
        if (t > 0) Render2D.horizontalGradient(x, y, 22, 12, 6, Colors.alpha(Theme.primary(), t), Colors.alpha(Theme.secondary(), t));
        Render2D.circle(x + 6 + 10 * t, y + 6, 4, 0xFFFFFFFF);
        return clicked(x - 2, y - 2, 26, 16);
    }

    /** Single-line text input with clipboard support. Returns the possibly edited value. */
    public String textField(String id, String value, String placeholder, String icon, int maxLength, float x, float y, float w, float h) {
        boolean hover = hovered(x, y, w, h);
        if (hover && pressed) {
            focus(id);
            focusClaimed = true;
        }
        boolean focus = id.equals(focused);
        float t = animate("fld:" + id, focus ? 1 : hover ? 0.4f : 0, 14);
        Render2D.rounded(x, y, w, h, 6, 0xFF15151D);
        Render2D.outline(x, y, w, h, 6, 0.7f, Colors.mix(Theme.BORDER, Theme.primary(), t));
        float tx = x + 7;
        if (icon != null) {
            Fonts.icon(icon, tx, y + (h - 9) / 2, 9, Theme.TEXT_FAINT);
            tx += 14;
        }
        if (focus) value = edit(value, maxLength);
        float size = 8;
        float ty = y + (h - Fonts.REGULAR.height(size)) / 2;
        float space = x + w - 6 - tx;
        clip(tx - 1, y, space + 2, h);
        if (value.isEmpty() && !focus) Fonts.REGULAR.draw(placeholder, tx, ty, size, Theme.TEXT_FAINT);
        caret = Math.min(caret, focus ? value.length() : caret);
        float caretX = focus ? Fonts.REGULAR.width(value.substring(0, caret), size) : 0;
        float shift = Math.max(0, caretX - space + 2);
        Fonts.REGULAR.draw(value, tx - shift, ty, size, Theme.TEXT);
        if (focus && System.currentTimeMillis() / 500 % 2 == 0) Render2D.rect(tx - shift + caretX, ty, 0.8f, Fonts.REGULAR.height(size), Theme.secondary());
        endClip();
        return value;
    }

    private String edit(String value, int maxLength) {
        caret = Math.max(0, Math.min(caret, value.length()));
        for (KeyPress key : keys) {
            String insert = "";
            if (key.code == Keyboard.KEY_V && Keyboard.isCtrlDown()) insert = StringUtil.filterText(Minecraft.getInstance().keyboardHandler.getClipboard());
            else if (key.code == Keyboard.KEY_C && Keyboard.isCtrlDown()) Minecraft.getInstance().keyboardHandler.setClipboard(value);
            else if (key.code == Keyboard.KEY_BACK) {
                int from = Keyboard.isCtrlDown() ? value.lastIndexOf(' ', Math.max(0, caret - 2)) + 1 : caret - 1;
                if (caret > 0) {
                    from = Math.max(0, Math.min(from, caret - 1));
                    value = value.substring(0, from) + value.substring(caret);
                    caret = from;
                }
            } else if (key.code == Keyboard.KEY_DELETE) {
                if (caret < value.length()) value = value.substring(0, caret) + value.substring(caret + 1);
            } else if (key.code == Keyboard.KEY_LEFT) caret = Math.max(0, caret - 1);
            else if (key.code == Keyboard.KEY_RIGHT) caret = Math.min(value.length(), caret + 1);
            else if (key.code == Keyboard.KEY_HOME) caret = 0;
            else if (key.code == Keyboard.KEY_END) caret = value.length();
            else if (StringUtil.isAllowedChatCharacter(key.character)) insert = String.valueOf(key.character);
            if (!insert.isEmpty()) {
                insert = insert.substring(0, Math.max(0, Math.min(insert.length(), maxLength - value.length())));
                value = value.substring(0, caret) + insert + value.substring(caret);
                caret += insert.length();
            }
        }
        return value;
    }

    /** True once when Enter is pressed while the field is focused. */
    public boolean submitted(String id) {
        if (!id.equals(focused)) return false;
        for (KeyPress key : keys) {
            if (key.code == Keyboard.KEY_RETURN || key.code == Keyboard.KEY_NUMPADENTER) return true;
        }
        return false;
    }

    public double slider(String id, double value, double min, double max, float x, float y, float w) {
        boolean hover = hovered(x - 3, y - 5, w + 6, 12);
        if (hover && pressed) active = id;
        boolean dragging = id.equals(active);
        if (dragging) value = min + Math.max(0, Math.min(1, (mouseX - x) / w)) * (max - min);
        float t = animate("sld:" + id, (float) ((value - min) / (max - min)), 24);
        Render2D.rounded(x, y, w, 3, 1.5f, 0xFF32323F);
        Render2D.horizontalGradient(x, y, Math.max(3, w * t), 3, 1.5f, Theme.primary(), Theme.secondary());
        Render2D.circle(x + w * t, y + 1.5f, 3.5f + animate("slh:" + id, hover || dragging ? 1 : 0, 14), 0xFFFFFFFF);
        return value;
    }

    /** Draws and edits one setting row; returns its height. */
    public float setting(String idPrefix, Setting<?> setting, float x, float y, float w) {
        String id = idPrefix + "." + setting.id();
        float control = Math.min(96, w * 0.45f);
        float right = x + w;
        boolean wide = setting instanceof TextSetting;
        float h = wide ? 36 : 24;
        String label = Fonts.MEDIUM.trim(setting.name(), 8, wide ? w : w - control - 8);
        Fonts.MEDIUM.draw(label, x, y + (wide ? 3 : 7), 8, Theme.TEXT);
        if (!setting.description().isEmpty() && hovered(x, y, w - control - 8, wide ? 14 : h)) tooltip(setting.description());

        if (setting instanceof BooleanSetting) {
            BooleanSetting flag = (BooleanSetting) setting;
            if (toggle(id, flag.on(), right - 22, y + 6)) flag.toggle();
        } else if (setting instanceof NumberSetting) {
            NumberSetting number = (NumberSetting) setting;
            String text = number.display();
            Fonts.REGULAR.drawRight(text, right, y + 7, 7.5f, Theme.TEXT_MUTED);
            float sliderW = control - 34;
            double next = slider(id, number.get(), number.min(), number.max(), right - control, y + 11, sliderW);
            if (next != number.get()) number.set(next);
        } else if (setting instanceof ModeSetting) {
            dropdown(id, (ModeSetting) setting, right - control, y + 3, control, 18);
        } else if (setting instanceof KeySetting) {
            keyButton(id, (KeySetting) setting, right - control, y + 3, control, 18);
        } else if (setting instanceof ColorSetting) {
            colorButton(id, (ColorSetting) setting, right - 52, y + 4, 52, 16);
        } else if (setting instanceof TextSetting) {
            TextSetting text = (TextSetting) setting;
            text.set(textField(id, text.get(), "", null, text.maxLength(), x, y + 15, w, 18));
        }
        return h;
    }

    public void dropdown(String id, ModeSetting mode, float x, float y, float w, float h) {
        boolean open = id.equals(popupId);
        boolean hover = hovered(x, y, w, h);
        Render2D.rounded(x, y, w, h, 5, hover || open ? Theme.SURFACE_HOVER : Theme.SURFACE);
        Render2D.outline(x, y, w, h, 5, 0.6f, open ? Theme.primary() : Theme.BORDER);
        Fonts.REGULAR.draw(Fonts.REGULAR.trim(mode.get(), 7.5f, w - 22), x + 7, y + (h - Fonts.REGULAR.height(7.5f)) / 2, 7.5f, Theme.TEXT);
        Fonts.icon("chevron-down", x + w - 13, y + (h - 8) / 2, 8, Theme.TEXT_MUTED);
        if (hover && pressed) {
            popupId = id;
            pressed = false;
            open = true;
        }
        if (!open) return;
        float listY = y + h + 2;
        float listH = mode.options().size() * 15 + 4;
        popupRect = new float[] {x, listY, w, listH};
        popup = () -> {
            Render2D.shadow(x, listY, w, listH, 5, 8, 0xA0000000);
            Render2D.rounded(x, listY, w, listH, 5, 0xFF1D1D28);
            Render2D.outline(x, listY, w, listH, 5, 0.6f, Theme.BORDER);
            float oy = listY + 2;
            for (String option : mode.options()) {
                boolean over = hovered(x + 2, oy, w - 4, 15);
                if (over) Render2D.rounded(x + 2, oy, w - 4, 15, 4, Theme.SURFACE_HOVER);
                Fonts.REGULAR.draw(option, x + 7, oy + 3, 7.5f, mode.is(option) ? Theme.secondary() : Theme.TEXT);
                if (over && pressed) {
                    mode.set(option);
                    closePopup();
                }
                oy += 15;
            }
        };
    }

    public void keyButton(String id, KeySetting key, float x, float y, float w, float h) {
        boolean hover = hovered(x, y, w, h);
        boolean listening = capturing == key;
        List<String> conflicts = Keybinds.conflicts(key);
        Render2D.rounded(x, y, w, h, 5, hover || listening ? Theme.SURFACE_HOVER : Theme.SURFACE);
        Render2D.outline(x, y, w, h, 5, 0.6f, listening ? Theme.secondary() : conflicts.isEmpty() ? Theme.BORDER : Theme.WARNING);
        String text = listening ? "Press a key\u2026" : Keybinds.displayName(key.key());
        Fonts.REGULAR.drawCentered(Fonts.REGULAR.trim(text, 7.5f, w - 8), x + w / 2, y + (h - Fonts.REGULAR.height(7.5f)) / 2, 7.5f,
                listening ? Theme.secondary() : key.isBound() ? Theme.TEXT : Theme.TEXT_FAINT);
        if (hover) tooltip(conflicts.isEmpty() ? "Click to bind. Backspace unbinds, Esc cancels." : "Also used by " + String.join(", ", conflicts));
        if (hover && pressed) capturing = key;
        else if (hover && rightPressed) key.unbind();
    }

    private void colorButton(String id, ColorSetting color, float x, float y, float w, float h) {
        boolean hover = hovered(x, y, w, h);
        checker(x, y, w, h);
        Render2D.rounded(x, y, w, h, 4, color.argb());
        Render2D.outline(x, y, w, h, 4, 0.8f, hover ? Theme.TEXT : 0x50FFFFFF);
        if (hover && pressed) {
            popupId = id;
            pressed = false;
            float[] hsb = Color.RGBtoHSB(color.argb() >> 16 & 255, color.argb() >> 8 & 255, color.argb() & 255, null);
            hue = hsb[0];
            hexText = ColorSetting.format(color.argb());
        }
        if (!id.equals(popupId)) return;
        float pw = 116;
        float ph = 112;
        float px = x + w - pw;
        float py = y + h + 3 + ph > canvasH ? y - ph - 3 : y + h + 3;
        popupRect = new float[] {px, py, pw, ph};
        popup = () -> colorPopup(id, color, px, py, pw, ph);
    }

    private float hue;
    private String hexText = "";
    private float canvasH = Float.MAX_VALUE;

    void setCanvasHeight(float height) { canvasH = height; }

    private void colorPopup(String id, ColorSetting color, float x, float y, float w, float h) {
        Render2D.shadow(x, y, w, h, 6, 8, 0xA0000000);
        Render2D.rounded(x, y, w, h, 6, 0xFF1D1D28);
        Render2D.outline(x, y, w, h, 6, 0.6f, Theme.BORDER);
        int argb = color.argb();
        float[] hsb = Color.RGBtoHSB(argb >> 16 & 255, argb >> 8 & 255, argb & 255, null);
        if (hsb[1] > 0 && hsb[2] > 0 && Math.abs(hsb[0] - hue) < 0.99f) hue = hsb[0];
        int alpha = argb >>> 24;
        float ax = x + 6;
        float ay = y + 6;
        float aw = w - 12;
        float ah = 46;
        Render2D.horizontalGradient(ax, ay, aw, ah, 3, 0xFFFFFFFF, Color.HSBtoRGB(hue, 1, 1));
        Render2D.verticalGradient(ax, ay, aw, ah, 3, 0x00000000, 0xFF000000);
        Float sx = drag(id + ":sb", ax, ay, aw, ah);
        float s = hsb[1];
        float b = hsb[2];
        boolean changed = false;
        if (sx != null) {
            s = clamp((mouseX - ax) / aw);
            b = 1 - clamp((mouseY - ay) / ah);
            changed = true;
        }
        Render2D.outline(ax + s * aw - 3, ay + (1 - b) * ah - 3, 6, 6, 3, 1, 0xFFFFFFFF);

        float hy = ay + ah + 6;
        for (int i = 0; i < 6; i++) {
            Render2D.horizontalGradient(ax + aw * i / 6, hy, aw / 6 + 0.3f, 6, 0, Color.HSBtoRGB(i / 6f, 1, 1), Color.HSBtoRGB((i + 1) / 6f, 1, 1));
        }
        if (drag(id + ":h", ax, hy - 1, aw, 8) != null) {
            hue = Math.min(0.9999f, clamp((mouseX - ax) / aw));
            changed = true;
        }
        Render2D.rounded(ax + hue * aw - 1, hy - 1, 2, 8, 1, 0xFFFFFFFF);

        float oy = hy + 11;
        checker(ax, oy, aw, 6);
        Render2D.horizontalGradient(ax, oy, aw, 6, 2, argb & 0xFFFFFF, argb | 0xFF000000);
        if (drag(id + ":a", ax, oy - 1, aw, 8) != null) {
            alpha = Math.round(clamp((mouseX - ax) / aw) * 255);
            changed = true;
        }
        Render2D.rounded(ax + alpha / 255f * aw - 1, oy - 1, 2, 8, 1, 0xFFFFFFFF);

        if (changed) {
            color.set(alpha << 24 | Color.HSBtoRGB(hue, s, b) & 0xFFFFFF);
            hexText = ColorSetting.format(color.argb());
        }
        String fieldId = id + ":hex";
        String edited = textField(fieldId, hexText, "#AARRGGBB", null, 9, ax, oy + 11, aw, 16);
        if (!edited.equals(hexText)) {
            hexText = edited;
            try {
                color.set(ColorSetting.parse(edited));
            } catch (IllegalArgumentException ignored) {
                // Half-typed value; keep the previous colour.
            }
        }
    }

    private Float drag(String id, float x, float y, float w, float h) {
        if (pressed && hovered(x, y, w, h)) active = id;
        return id.equals(active) ? mouseX : null;
    }

    private static float clamp(float v) { return Math.max(0, Math.min(1, v)); }

    private static void checker(float x, float y, float w, float h) {
        Render2D.rounded(x, y, w, h, 3, 0xFF55555F);
        for (int i = 0; i * 4 < w - 4; i++) Render2D.rect(x + 2 + i * 4, i % 2 == 0 ? y + 1 : y + h / 2, Math.min(4, w - 4 - i * 4), h / 2 - 1, 0xFF85858F);
    }

    public void closePopup() {
        popupId = null;
        popupRect = null;
        popup = null;
    }

    private void drawTooltip(float canvasW, float canvasH) {
        List<String> lines = wrap(tooltip, 7.5f, 170);
        float w = 0;
        for (String line : lines) w = Math.max(w, Fonts.REGULAR.width(line, 7.5f));
        w += 12;
        float h = lines.size() * 10 + 7;
        float x = Math.min(mouseX + 8, canvasW - w - 4);
        float y = mouseY + 12 + h > canvasH ? mouseY - h - 4 : mouseY + 12;
        Render2D.rounded(x, y, w, h, 5, 0xFA24242F);
        Render2D.outline(x, y, w, h, 5, 0.6f, Theme.BORDER);
        for (int i = 0; i < lines.size(); i++) Fonts.REGULAR.draw(lines.get(i), x + 6, y + 3.5f + i * 10, 7.5f, Theme.TEXT);
    }

    public static List<String> wrap(String text, float size, float maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() > 0 && Fonts.REGULAR.width(line + " " + word, size) > maxWidth) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) line.append(' ');
            line.append(word);
        }
        lines.add(line.toString());
        return lines;
    }
}

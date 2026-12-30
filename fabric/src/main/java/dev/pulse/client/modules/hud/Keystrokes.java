package dev.pulse.client.modules.hud;

import dev.pulse.client.event.MouseEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.service.Keybinds;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;

public final class Keystrokes extends HudModule {
    private static final float KEY = 20;
    private static final float GAP = 2;
    private static final float WIDTH = KEY * 3 + GAP * 2;
    private static final float SPACE = 11;

    private final BooleanSetting mouse = add(new BooleanSetting("mouse", "Mouse buttons", "Show left and right click", true));
    private final BooleanSetting cps = add(new BooleanSetting("cps", "Clicks per second", "Show the click rate on the mouse buttons", true), mouse::on);
    private final BooleanSetting space = add(new BooleanSetting("space", "Jump key", "Show the jump key", true));
    private final ColorSetting pressedColor = add(new ColorSetting("pressedColor", "Pressed colour", "", 0xD08B5CFF));
    private final ColorSetting pressedText = add(new ColorSetting("pressedText", "Pressed text colour", "", 0xFFFFFFFF));

    private final ClickCounter left = new ClickCounter();
    private final ClickCounter right = new ClickCounter();
    private final float[] glow = new float[7];
    private long lastDraw;

    public Keystrokes() {
        super("keystrokes", "Keystrokes", "Shows your movement keys and mouse buttons as you press them", Category.HUD, "keyboard", 0, 2, 4, -4);
    }

    @Override protected void onDisable() {
        left.clear();
        right.clear();
    }

    @SubscribeEvent public void onMouse(MouseEvent event) {
        if (!event.buttonstate) return;
        if (event.button == 0) left.click(System.currentTimeMillis());
        else if (event.button == 1) right.click(System.currentTimeMillis());
    }

    @Override public float width(boolean preview) { return WIDTH; }

    @Override public float height(boolean preview) {
        return KEY * 2 + GAP + (mouse.on() ? KEY + GAP : 0) + (space.on() ? SPACE + GAP : 0);
    }

    /** Keys draw their own tiles instead of one shared panel. */
    @Override protected boolean drawsOwnBackground() { return true; }

    @Override protected void draw(float partialTicks, boolean preview) {
        long now = System.currentTimeMillis();
        float ease = 1 - (float) Math.exp(-(now - lastDraw) / 45.0);
        lastDraw = now;
        Options keys = mc.options;
        float step = KEY + GAP;
        key(0, keys.keyUp, step, 0, KEY, KEY, ease, null);
        key(1, keys.keyLeft, 0, step, KEY, KEY, ease, null);
        key(2, keys.keyDown, step, step, KEY, KEY, ease, null);
        key(3, keys.keyRight, step * 2, step, KEY, KEY, ease, null);
        float y = step * 2;
        if (mouse.on()) {
            float half = (WIDTH - GAP) / 2;
            key(4, keys.keyAttack, 0, y, half, KEY, ease, cps.on() ? left.count(now) + " CPS" : "");
            key(5, keys.keyUse, half + GAP, y, half, KEY, ease, cps.on() ? right.count(now) + " CPS" : "");
            y += step;
        }
        if (space.on()) {
            int text = tile(6, isDown(keys.keyJump), 0, y, WIDTH, SPACE, ease);
            Render2D.rounded(WIDTH / 2 - 11, y + SPACE / 2 - 0.75f, 22, 1.5f, 0.75f, text);
        }
    }

    /** @param clicks null for keyboard keys, otherwise the second line of a mouse button */
    private void key(int index, KeyMapping binding, float x, float y, float w, float h, float ease, String clicks) {
        int color = tile(index, isDown(binding), x, y, w, h, ease);
        String label = clicks == null ? Keybinds.displayName(Keybinds.code(binding)) : index == 4 ? "LMB" : "RMB";
        if (label.length() > 4) label = label.substring(0, 4);
        boolean twoLines = clicks != null && !clicks.isEmpty();
        text(label, x + (w - textWidth(label)) / 2, y + (twoLines ? 1 : (h - lineHeight()) / 2), color);
        if (twoLines) smallText(clicks, x + w / 2, y + h - 8, color);
    }

    private int tile(int index, boolean down, float x, float y, float w, float h, float ease) {
        glow[index] += ((down ? 1 : 0) - glow[index]) * ease;
        int fill = background.on() ? backgroundColor.argb() : 0;
        Render2D.rounded(x, y, w, h, 4, Colors.mix(fill, pressedColor.argb(), glow[index]));
        return Colors.mix(textColor.argb(), pressedText.argb(), glow[index]);
    }

    /** Reads the physical key, so toggled sprint or sneak never shows as a key press. */
    private static boolean isDown(KeyMapping binding) { return mc.screen == null && Keybinds.isDown(Keybinds.code(binding)); }
}

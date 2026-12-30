package dev.pulse.client.hud;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

/**
 * A module with a draggable on-screen element.
 *
 * <p>Position is an anchor (left/centre/right, top/middle/bottom) plus an offset, so layouts survive resolution and
 * GUI-scale changes. Subclasses report their unscaled size and draw with (0, 0) as their top-left corner.
 */
public abstract class HudModule extends Module {
    protected static final Minecraft mc = Minecraft.getMinecraft();
    public static final float TEXT_SIZE = 9;

    private final NumberSetting anchorX;
    private final NumberSetting anchorY;
    private final NumberSetting offsetX;
    private final NumberSetting offsetY;
    /** True while the element is where it placed itself, false once the user has moved it. */
    private final BooleanSetting automatic = add(new BooleanSetting("automatic", "Placed automatically", "", false), () -> false);
    public final NumberSetting scale = add(new NumberSetting("scale", "Scale", "Size of the element", 1, 0.5, 3, 0.05, "x"));
    public final ModeSetting font = add(new ModeSetting("font", "Font", "Typeface used by this element", "Pulse", "Minecraft"));
    public final ColorSetting textColor = add(new ColorSetting("textColor", "Text colour", "", Theme.TEXT));
    public final BooleanSetting background = add(new BooleanSetting("background", "Background", "Draw a panel behind the element", true));
    public final ColorSetting backgroundColor = add(new ColorSetting("backgroundColor", "Background colour", "Includes opacity", Theme.HUD_BACKGROUND), background::on);

    /** Anchors: 0 = left/top, 1 = centre, 2 = right/bottom. Offsets are in GUI units towards the bottom right. */
    protected HudModule(String id, String name, String description, Category category, String icon, int anchorX, int anchorY, double offsetX, double offsetY) {
        super(id, name, description, category, icon);
        this.anchorX = add(new NumberSetting("anchorX", "Anchor X", "", anchorX, 0, 2, 1), () -> false);
        this.anchorY = add(new NumberSetting("anchorY", "Anchor Y", "", anchorY, 0, 2, 1), () -> false);
        this.offsetX = add(new NumberSetting("offsetX", "Offset X", "", offsetX, -4000, 4000, 0.25), () -> false);
        this.offsetY = add(new NumberSetting("offsetY", "Offset Y", "", offsetY, -4000, 4000, 0.25), () -> false);
    }

    /** An element without a place of its own: it takes the first free one when it is switched on. */
    protected HudModule(String id, String name, String description, Category category, String icon) {
        this(id, name, description, category, icon, 0, 0, HudPlacement.UNPLACED, HudPlacement.UNPLACED);
    }

    /** Whether the element finds its own place instead of having a fixed default. */
    public final boolean placesItself() { return offsetX.defaultValue() == HudPlacement.UNPLACED; }

    public final boolean isUnplaced() { return offsetX.get() == HudPlacement.UNPLACED && offsetY.get() == HudPlacement.UNPLACED; }

    @Override protected final void beforeEnable() {
        if (!placesItself() || mc == null || PulseClient.modules() == null) return;
        // While the client starts, the window does not have its final size yet, so only a missing place is chosen then.
        if (!isUnplaced() && !(automatic.on() && mc.theWorld != null && HudPlacement.collides(this))) return;
        HudPlacement.place(this);
        automatic.set(true);
    }

    /** Unscaled size. With preview, assume sample content so the HUD editor always has something to show. */
    public abstract float width(boolean preview);
    public abstract float height(boolean preview);

    /** Draws at the origin. The background has already been drawn. */
    protected abstract void draw(float partialTicks, boolean preview);

    /** Return true to draw the background in draw() instead of as one panel. */
    protected boolean drawsOwnBackground() { return false; }

    /** Return false to skip the element, e.g. when there are no active effects. */
    public boolean hasContent() { return true; }

    public final void render(float screenW, float screenH, float guiScale, float partialTicks, boolean preview) {
        float s = scale.asFloat();
        Render2D.setPixelScale(guiScale * s);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x(screenW, preview), y(screenH, preview), 0);
        GlStateManager.scale(s, s, 1);
        if (background.on() && !drawsOwnBackground()) Render2D.rounded(0, 0, width(preview), height(preview), 4, backgroundColor.argb());
        draw(partialTicks, preview);
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
        Render2D.setPixelScale(guiScale);
    }

    public final float x(float screenW, boolean preview) {
        return place(anchorX.asInt(), offsetX.asFloat(), screenW, width(preview) * scale.asFloat());
    }

    public final float y(float screenH, boolean preview) {
        return place(anchorY.asInt(), offsetY.asFloat(), screenH, height(preview) * scale.asFloat());
    }

    static float place(int anchor, float offset, float screen, float size) {
        float position = anchor == 0 ? offset : anchor == 1 ? (screen - size) / 2 + offset : screen - size + offset;
        return Math.max(0, Math.min(Math.max(0, screen - size), position));
    }

    /** Moves the element and re-anchors it to the nearest screen region. */
    public final void moveTo(float x, float y, float screenW, float screenH) {
        float w = width(true) * scale.asFloat();
        float h = height(true) * scale.asFloat();
        int ax = anchorFor(x + w / 2, screenW);
        int ay = anchorFor(y + h / 2, screenH);
        anchorX.set((double) ax);
        anchorY.set((double) ay);
        offsetX.set((double) offsetFor(ax, x, screenW, w));
        offsetY.set((double) offsetFor(ay, y, screenH, h));
        automatic.set(false);
    }

    static int anchorFor(float center, float screen) { return center < screen / 3 ? 0 : center > screen * 2 / 3 ? 2 : 1; }

    static float offsetFor(int anchor, float position, float screen, float size) {
        return anchor == 0 ? position : anchor == 1 ? position - (screen - size) / 2 : position - (screen - size);
    }

    // --- text in the element's chosen font ---

    protected final void text(String text, float x, float y, int argb) {
        if (font.is("Minecraft")) mc.fontRendererObj.drawStringWithShadow(text, x, y + 1, argb);
        else Fonts.MEDIUM.draw(text, x, y, TEXT_SIZE, argb);
    }

    /** Centred secondary text, two thirds of the normal size. */
    protected final void smallText(String text, float centerX, float y, int argb) {
        if (font.is("Minecraft")) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(centerX, y, 0);
            GlStateManager.scale(0.65f, 0.65f, 1);
            mc.fontRendererObj.drawStringWithShadow(text, -mc.fontRendererObj.getStringWidth(text) / 2f, 0, argb);
            GlStateManager.popMatrix();
        } else {
            Fonts.MEDIUM.drawCentered(text, centerX, y, TEXT_SIZE * 0.65f, argb);
        }
    }

    protected final float textWidth(String text) {
        return font.is("Minecraft") ? mc.fontRendererObj.getStringWidth(text) : Fonts.MEDIUM.width(text, TEXT_SIZE);
    }

    protected final float lineHeight() { return font.is("Minecraft") ? 10 : 11; }
}

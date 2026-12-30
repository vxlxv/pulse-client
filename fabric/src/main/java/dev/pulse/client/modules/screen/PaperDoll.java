package dev.pulse.client.modules.screen;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Gfx;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;

public final class PaperDoll extends HudModule {
    private static final float W = 34;
    private static final float H = 62;

    private final BooleanSetting follow = add(new BooleanSetting("follow", "Follow your view", "Turn the head as you look up and down", true));
    private final BooleanSetting onlyActive = add(new BooleanSetting("onlyActive", "Only while moving", "Show it while you sprint, sneak or ride", false));

    public PaperDoll() {
        super("paper_doll", "Paper Doll", "A small picture of your player with armour and held item", Category.HUD, "person-standing");
    }

    @Override public boolean hasContent() {
        if (mc.player == null || !mc.options.getCameraType().isFirstPerson()) return false;
        return !onlyActive.on() || mc.player.isSprinting() || mc.player.isShiftKeyDown() || mc.player.isPassenger();
    }

    @Override public float width(boolean preview) { return W; }
    @Override public float height(boolean preview) { return H; }

    @Override protected void draw(float partialTicks, boolean preview) {
        if (mc.player == null) {
            Fonts.icon("user", W / 2 - 10, H / 2 - 10, 20, Theme.TEXT_MUTED);
            return;
        }
        // The game draws the figure into a picture of its own, which needs its place on the screen instead of the current matrix.
        Matrix3x2f pose = Gfx.graphics().pose();
        Vector2f from = pose.transformPosition(new Vector2f(0, 0));
        Vector2f to = pose.transformPosition(new Vector2f(W, H));
        float cx = (from.x + to.x) / 2;
        float cy = (from.y + to.y) / 2;
        double pitch = follow.on() ? mc.player.getXRot() / 60.0 : 0;
        InventoryScreen.renderEntityInInventoryFollowsMouse(Gfx.graphics(), Math.round(from.x), Math.round(from.y), Math.round(to.x), Math.round(to.y),
                Math.max(1, Math.round((to.y - from.y) / H * 27)), 0.0625f, cx + 20, (float) (cy + 40 * Math.tan(pitch)), mc.player);
    }
}

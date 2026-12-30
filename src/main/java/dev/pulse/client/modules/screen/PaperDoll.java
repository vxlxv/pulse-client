package dev.pulse.client.modules.screen;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;

public final class PaperDoll extends HudModule {
    private static final float W = 34;
    private static final float H = 62;

    private final BooleanSetting follow = add(new BooleanSetting("follow", "Follow your view", "Turn the head as you look up and down", true));
    private final BooleanSetting onlyActive = add(new BooleanSetting("onlyActive", "Only while moving", "Show it while you sprint, sneak or ride", false));

    public PaperDoll() {
        super("paper_doll", "Paper Doll", "A small picture of your player with armour and held item", Category.HUD, "person-standing");
    }

    @Override public boolean hasContent() {
        if (mc.thePlayer == null || mc.gameSettings.thirdPersonView != 0) return false;
        return !onlyActive.on() || mc.thePlayer.isSprinting() || mc.thePlayer.isSneaking() || mc.thePlayer.isRiding();
    }

    @Override public float width(boolean preview) { return W; }
    @Override public float height(boolean preview) { return H; }

    @Override protected void draw(float partialTicks, boolean preview) {
        if (mc.thePlayer == null) {
            Fonts.icon("user", W / 2 - 10, H / 2 - 10, 20, Theme.TEXT_MUTED);
            return;
        }
        GlStateManager.enableDepth();
        GlStateManager.color(1, 1, 1, 1);
        GuiInventory.drawEntityOnScreen((int) W / 2, (int) H - 5, 26, 20, follow.on() ? -mc.thePlayer.rotationPitch / 2 : 0, mc.thePlayer);
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.disableLighting();
    }
}

package dev.pulse.client.modules.info;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;

public final class TargetBlock extends HudModule {
    public TargetBlock() {
        super("target_block", "Block Information", "The block under the crosshair and held-tool harvest status", Category.HUD, "crosshair");
    }

    @Override public boolean hasContent() {
        return previewContent() || (mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK);
    }

    private boolean previewContent() { return false; }

    @Override public float width(boolean preview) { return 150; }
    @Override public float height(boolean preview) { return 40; }

    @Override protected void draw(float partialTicks, boolean preview) {
        if (preview && !isLiveBlock()) {
            ItemStack sample = new ItemStack(net.minecraft.init.Blocks.stone);
            drawIcon(sample, 4, 4);
            text("Stone", 24, 5, textColor.argb());
            text("Tool: pickaxe", 24, 17, Theme.TEXT_MUTED);
            text("Can harvest: yes", 24, 29, Theme.SUCCESS);
            return;
        }
        MovingObjectPosition look = mc.objectMouseOver;
        if (look == null || look.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        BlockPos pos = look.getBlockPos();
        IBlockState state = mc.theWorld.getBlockState(pos);
        Block block = state.getBlock();
        ItemStack icon = new ItemStack(block, 1, block.getMetaFromState(state));
        drawIcon(icon, 4, 4);
        text(block.getLocalizedName(), 24, 5, textColor.argb());
        String tool = block.getHarvestTool(state);
        text("Tool: " + (tool == null ? "none" : tool), 24, 17, Theme.TEXT_MUTED);
        boolean harvest = mc.thePlayer != null && block.canHarvestBlock(mc.theWorld, pos, mc.thePlayer);
        text("Can harvest: " + (harvest ? "yes" : "no"), 24, 29, harvest ? Theme.SUCCESS : Theme.DANGER);
    }

    private boolean isLiveBlock() {
        return mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;
    }

    private void drawIcon(ItemStack stack, float x, float y) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableDepth();
        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().renderItemAndEffectIntoGUI(stack, 0, 0);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableDepth();
        GlStateManager.enableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }
}

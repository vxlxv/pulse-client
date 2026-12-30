package dev.pulse.client.modules.info;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.modules.hud.ItemIcons;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Theme;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;

public final class TargetBlock extends HudModule {
    public TargetBlock() {
        super("target_block", "Block Information", "The block under the crosshair, the tool it needs and whether yours is right", Category.HUD, "crosshair");
    }

    private static boolean aimsAtBlock() {
        return mc.theWorld != null && mc.thePlayer != null && mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;
    }

    /** Null for blocks that have no item, such as fire. */
    private static ItemStack blockItem() {
        if (!aimsAtBlock()) return new ItemStack(Blocks.stone);
        BlockPos pos = mc.objectMouseOver.getBlockPos();
        ItemStack stack = mc.theWorld.getBlockState(pos).getBlock().getPickBlock(mc.objectMouseOver, mc.theWorld, pos, mc.thePlayer);
        return stack == null || stack.getItem() == null ? null : stack;
    }

    private static String blockName() {
        ItemStack item = blockItem();
        return item == null ? mc.theWorld.getBlockState(mc.objectMouseOver.getBlockPos()).getBlock().getLocalizedName() : item.getDisplayName();
    }

    private static String tool() {
        if (!aimsAtBlock()) return "pickaxe";
        IBlockState state = mc.theWorld.getBlockState(mc.objectMouseOver.getBlockPos());
        String tool = state.getBlock().getHarvestTool(state);
        return tool == null ? "any tool" : tool;
    }

    @Override public boolean hasContent() { return aimsAtBlock(); }
    @Override public float width(boolean preview) { return 32 + Math.max(textWidth(blockName()), textWidth(tool()) + 12); }
    @Override public float height(boolean preview) { return 28; }

    @Override protected void draw(float partialTicks, boolean preview) {
        ItemStack item = blockItem();
        if (item != null) ItemIcons.draw(item, 5, 6);
        text(blockName(), 26, 4, textColor.argb());
        boolean harvests = !aimsAtBlock() || harvests(mc.objectMouseOver.getBlockPos());
        Fonts.icon(harvests ? "check" : "x", 26, 16, 8, harvests ? Theme.SUCCESS : Theme.DANGER);
        text(tool(), 37, 15, Theme.TEXT_MUTED);
    }

    private static boolean harvests(BlockPos pos) { return mc.theWorld.getBlockState(pos).getBlock().canHarvestBlock(mc.theWorld, pos, mc.thePlayer); }
}

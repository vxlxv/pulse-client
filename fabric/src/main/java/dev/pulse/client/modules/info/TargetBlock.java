package dev.pulse.client.modules.info;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.modules.hud.ItemIcons;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Stacks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class TargetBlock extends HudModule {
    public TargetBlock() {
        super("target_block", "Block Information", "The block under the crosshair, the tool it needs and whether yours is right", Category.HUD, "crosshair");
    }

    /** Null while the player looks at something else. */
    private static BlockPos target() {
        return mc.level != null && mc.player != null && mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK ? hit.getBlockPos() : null;
    }

    private static BlockState state() {
        BlockPos target = target();
        return target == null ? Blocks.STONE.defaultBlockState() : mc.level.getBlockState(target);
    }

    /** Null for blocks that have no item, such as fire. */
    private static ItemStack blockItem() {
        BlockPos target = target();
        return Stacks.orNull(target == null ? new ItemStack(Blocks.STONE) : state().getCloneItemStack(mc.level, target, false));
    }

    private static String blockName() { return state().getBlock().getName().getString(); }

    private static String tool() {
        BlockState state = state();
        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE)) return "pickaxe";
        if (state.is(BlockTags.MINEABLE_WITH_AXE)) return "axe";
        if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) return "shovel";
        return state.is(BlockTags.MINEABLE_WITH_HOE) ? "hoe" : "any tool";
    }

    @Override public boolean hasContent() { return target() != null; }
    @Override public float width(boolean preview) { return 32 + Math.max(textWidth(blockName()), textWidth(tool()) + 12); }
    @Override public float height(boolean preview) { return 28; }

    @Override protected void draw(float partialTicks, boolean preview) {
        ItemStack item = blockItem();
        if (item != null) ItemIcons.draw(item, 5, 6);
        text(blockName(), 26, 4, textColor.argb());
        boolean harvests = target() == null || mc.player.hasCorrectToolForDrops(state());
        Fonts.icon(harvests ? "check" : "x", 26, 16, 8, harvests ? Theme.SUCCESS : Theme.DANGER);
        text(tool(), 37, 15, Theme.TEXT_MUTED);
    }
}

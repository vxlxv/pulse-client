package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Replaces the thin black frame around the block you are looking at. */
public final class BlockOutline extends Module {
    private final ColorSetting color = add(new ColorSetting("color", "Line colour", "", 0xFF8B5CFF));
    private final NumberSetting width = add(new NumberSetting("width", "Line width", "", 2, 1, 8, 0.5, " px"));
    private final BooleanSetting fill = add(new BooleanSetting("fill", "Fill", "Also tint the faces of the block", true));
    private final ColorSetting fillColor = add(new ColorSetting("fillColor", "Fill colour", "", 0x3022D3EE), fill::on);

    public BlockOutline() {
        super("block_outline", "Block Outline", "Your own colours for the frame around the block you are looking at", Category.VISUAL, "square-dashed");
    }

    @SubscribeEvent public void onHighlight(DrawBlockHighlightEvent event) {
        World world = event.player.worldObj;
        if (event.subID != 0 || event.target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        BlockPos pos = event.target.getBlockPos();
        Block block = world.getBlockState(pos).getBlock();
        if (block.getMaterial() == Material.air || !world.getWorldBorder().contains(pos)) return;
        event.setCanceled(true);
        block.setBlockBoundsBasedOnState(world, pos);
        AxisAlignedBB box = block.getSelectedBoundingBox(world, pos).expand(0.002, 0.002, 0.002);
        WorldShapes.begin();
        if (fill.on()) WorldShapes.fill(box, fillColor.argb());
        WorldShapes.outline(box, color.argb(), width.asFloat());
        WorldShapes.end();
    }
}

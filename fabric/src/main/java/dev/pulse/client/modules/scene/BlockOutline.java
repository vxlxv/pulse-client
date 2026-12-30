package dev.pulse.client.modules.scene;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.WorldShapes;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Replaces the thin black frame around the block you are looking at. */
public final class BlockOutline extends Module {
    private static BlockOutline instance;
    private final ColorSetting color = add(new ColorSetting("color", "Line colour", "", 0xFF8B5CFF));
    private final NumberSetting width = add(new NumberSetting("width", "Line width", "", 2, 1, 8, 0.5, " px"));
    private final BooleanSetting fill = add(new BooleanSetting("fill", "Fill", "Also tint the faces of the block", true));
    private final ColorSetting fillColor = add(new ColorSetting("fillColor", "Fill colour", "", 0x3022D3EE), fill::on);

    public BlockOutline() {
        super("block_outline", "Block Outline", "Your own colours for the frame around the block you are looking at", Category.VISUAL, "square-dashed");
        instance = this;
    }

    /** @return whether the outline was drawn here instead of by the game */
    public static boolean draw(Level level, Entity viewer, HitResult target) {
        if (instance == null || !instance.isEnabled() || !(target instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return false;
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || !level.getWorldBorder().isWithinBounds(pos)) return true;
        instance.draw(state.getShape(level, pos, CollisionContext.of(viewer)), pos);
        return true;
    }

    private void draw(VoxelShape shape, BlockPos pos) {
        if (fill.on()) for (AABB box : shape.toAabbs()) WorldShapes.fill(box.move(pos).inflate(0.002), fillColor.argb());
        Vec3 origin = Vec3.atLowerCornerOf(pos);
        shape.forAllEdges((x1, y1, z1, x2, y2, z2) -> WorldShapes.line(origin.add(x1, y1, z1), origin.add(x2, y2, z2), color.argb(), width.asFloat()));
    }
}

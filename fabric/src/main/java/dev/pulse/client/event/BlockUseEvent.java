package dev.pulse.client.event;

import net.minecraft.core.BlockPos;

/** The player right-clicked a block. */
public final class BlockUseEvent extends Event {
    public final BlockPos pos;

    public BlockUseEvent(BlockPos pos) { this.pos = pos; }
}

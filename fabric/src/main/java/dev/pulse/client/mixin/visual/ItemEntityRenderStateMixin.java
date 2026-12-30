package dev.pulse.client.mixin.visual;

import dev.pulse.client.modules.visual.ItemPhysics;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public abstract class ItemEntityRenderStateMixin implements ItemPhysics.State {
    @Unique private boolean pulse$airborne;

    @Override public boolean pulse$airborne() { return pulse$airborne; }

    @Override public void pulse$setAirborne(boolean airborne) { pulse$airborne = airborne; }
}

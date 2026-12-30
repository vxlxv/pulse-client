package dev.pulse.client.mixin.gameplay;

import net.minecraft.client.gui.GuiIngame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiIngame.class)
public interface GuiIngameTitleAccessor {
    @Accessor("displayedTitle") String pulse$title();
}

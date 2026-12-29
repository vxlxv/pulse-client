package dev.pulse.client.mixin.gameplay;

import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.IChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiDisconnected.class)
public interface GuiDisconnectedAccessor {
    @Accessor("message") IChatComponent pulse$message();
    @Accessor("parentScreen") GuiScreen pulse$parent();
}

package dev.pulse.client.mixin.social;

import com.mojang.datafixers.util.Pair;
import dev.pulse.client.modules.social.StreamMode;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugColumn;
import net.minecraft.client.gui.components.debug.DebugGroupContents;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DebugGroupContents.class)
public abstract class DebugScreenOverlayMixin {
    @Shadow @Final private List<String> lines;
    @Shadow @Final private List<Pair<String, Component>> facts;

    @Inject(method = "extract", at = @At("HEAD"))
    private void pulse$hidePosition(GuiGraphicsExtractor graphics, int top, Font font, DebugColumn.Side side, int width, CallbackInfoReturnable<Rect2i> cir) {
        lines.removeIf(line -> StreamMode.debugLines(List.of(line)).isEmpty());
        facts.removeIf(fact -> StreamMode.debugLines(List.of(fact.getFirst() + ":")).isEmpty());
    }
}

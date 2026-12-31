package dev.pulse.client.mixin.core;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.platform.FramerateLimitTracker;
import dev.pulse.client.PulseClient;
import dev.pulse.client.modules.screen.IdleSaver;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FramerateLimitTracker.class)
public abstract class FramerateLimitMixin {
    @Shadow private long latestInputTime;

    @ModifyReturnValue(method = "getFramerateLimit", at = @At("RETURN"))
    private int pulse$limit(int vanilla) {
        if (PulseClient.settings() == null) return vanilla;
        int limit = IdleSaver.limit(vanilla, Util.getMillis() - latestInputTime);
        boolean background = PulseClient.settings().limitUnfocused.on() && !Minecraft.getInstance().isWindowActive();
        return background ? Math.min(limit, PulseClient.settings().unfocusedFps.asInt()) : limit;
    }
}

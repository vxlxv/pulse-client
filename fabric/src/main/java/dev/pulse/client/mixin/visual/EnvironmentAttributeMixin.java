package dev.pulse.client.mixin.visual;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.pulse.client.modules.scene.TimeChanger;
import dev.pulse.client.modules.visual.SeenWeather;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.WeatherAttributes;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.LongSupplier;

/** Time and weather as they are seen. Only the client's own world is affected, never the one a local server simulates. */
@Mixin(EnvironmentAttributeSystem.class)
public abstract class EnvironmentAttributeMixin {
    @ModifyVariable(method = "addDefaultLayers", at = @At("STORE"))
    private static LongSupplier pulse$timeOfDay(LongSupplier time, EnvironmentAttributeSystem.Builder builder, Level level) {
        return level.isClientSide() ? () -> TimeChanger.isActive() ? TimeChanger.time() : time.getAsLong() : time;
    }

    @WrapOperation(method = "addDefaultLayers", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/WeatherAttributes$WeatherAccess;from(Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/attribute/WeatherAttributes$WeatherAccess;"))
    private static WeatherAttributes.WeatherAccess pulse$weather(Level level, Operation<WeatherAttributes.WeatherAccess> original) {
        WeatherAttributes.WeatherAccess weather = original.call(level);
        if (!level.isClientSide()) return weather;
        return new SeenWeather(weather);
    }
}

package dev.pulse.client.modules.screen;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class IdleSaver extends Module {
    private static IdleSaver instance;

    private final NumberSetting minutes = add(new NumberSetting("minutes", "After", "Without keyboard or mouse", 3, 1, 30, 1, " min"));
    private final NumberSetting fps = add(new NumberSetting("fps", "Limit to", "", 15, 5, 60, 5, " fps"));

    private long lastHeld;

    public IdleSaver() {
        super("idle_saver", "Idle Saver", "Lowers the frame rate while you are away from the keyboard. It does not stop servers from removing idle players", Category.PERFORMANCE, "battery-low");
        instance = this;
    }

    /** A held key reports nothing new, so walking is checked separately. */
    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.keyBindForward.isKeyDown() || mc.gameSettings.keyBindBack.isKeyDown() || mc.gameSettings.keyBindLeft.isKeyDown() || mc.gameSettings.keyBindRight.isKeyDown() || mc.gameSettings.keyBindAttack.isKeyDown() || mc.gameSettings.keyBindUseItem.isKeyDown()) lastHeld = System.currentTimeMillis();
    }

    /** The frame limit to use now. {@code idle} is the time since the last input. */
    public static int limit(int current, long idle) {
        if (instance == null || !instance.isEnabled()) return current;
        long quiet = Math.min(idle, System.currentTimeMillis() - instance.lastHeld);
        return limit(current, quiet, instance.minutes.asInt(), instance.fps.asInt());
    }

    static int limit(int current, long quiet, int minutes, int fps) { return quiet >= minutes * 60_000L ? Math.min(current, fps) : current; }
}

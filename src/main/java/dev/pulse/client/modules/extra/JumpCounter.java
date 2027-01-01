package dev.pulse.client.modules.extra;

import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Collections;
import java.util.List;

public final class JumpCounter extends TextHudModule {
    private int jumps;
    private boolean wasGrounded;

    public JumpCounter() {
        super("jump_counter", "Jump Counter", "Your jumps in this session", Category.HUD, "arrow-up");
    }

    @Override protected void onEnable() {
        jumps = 0;
        wasGrounded = mc.thePlayer != null && mc.thePlayer.onGround;
    }

    @Override protected void onDisable() { jumps = 0; }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.theWorld == null) return;
        boolean grounded = mc.thePlayer.onGround;
        boolean held = mc.gameSettings.keyBindJump.isKeyDown();
        boolean count = JumpCounterLogic.shouldCount(wasGrounded, grounded, mc.thePlayer.motionY, held,
                mc.thePlayer.isInWater(), mc.thePlayer.isOnLadder(), mc.thePlayer.capabilities.isFlying);
        if (count) jumps++;
        wasGrounded = grounded;
    }

    public int jumps() { return jumps; }

    @Override protected List<Line> lines(boolean preview) {
        return Collections.singletonList(new Line("JUMPS", preview ? "12" : String.valueOf(jumps)));
    }
}

package dev.pulse.client.modules.extra;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.hud.TextHudModule;
import dev.pulse.client.module.Category;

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
        wasGrounded = mc.player != null && mc.player.onGround();
    }

    @Override protected void onDisable() { jumps = 0; }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.player == null || mc.level == null) return;
        boolean grounded = mc.player.onGround();
        boolean held = mc.options.keyJump.isDown();
        boolean count = JumpCounterLogic.shouldCount(wasGrounded, grounded, mc.player.getDeltaMovement().y, held,
                mc.player.isInWater(), mc.player.onClimbable(), mc.player.getAbilities().flying);
        if (count) jumps++;
        wasGrounded = grounded;
    }

    public int jumps() { return jumps; }

    @Override protected List<Line> lines(boolean preview) {
        return Collections.singletonList(new Line("JUMPS", preview ? "12" : String.valueOf(jumps)));
    }
}

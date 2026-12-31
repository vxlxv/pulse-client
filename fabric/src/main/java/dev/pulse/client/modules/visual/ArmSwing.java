package dev.pulse.client.modules.visual;

import net.minecraft.client.player.LocalPlayer;

/** Moves the arm on screen without telling the server. */
final class ArmSwing {
    private ArmSwing() { }

    static void show(LocalPlayer player) {
        if (player.swinging && player.swingTime < 3 && player.swingTime >= 0) return;
        player.swingTime = -1;
        player.swinging = true;
        player.swingingArm = player.getUsedItemHand();
    }
}

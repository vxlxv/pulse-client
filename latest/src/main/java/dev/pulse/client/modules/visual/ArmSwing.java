package dev.pulse.client.modules.visual;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.component.SwingAnimation;

/** Moves the arm on screen without telling the server. */
final class ArmSwing {
    private ArmSwing() { }

    static void show(LocalPlayer player) { player.swing(player.getUsedItemHand(), SwingAnimation.DEFAULT, false); }
}

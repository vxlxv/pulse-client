package dev.pulse.client.modules.extra;

final class JumpCounterLogic {
    private JumpCounterLogic() { }

    static boolean shouldCount(boolean wasGrounded, boolean grounded, double upwardMotion,
                                boolean jumpHeld, boolean inWater, boolean climbing, boolean flying) {
        if (!jumpHeld || grounded || !wasGrounded || inWater || climbing || flying) return false;
        return upwardMotion >= 0.35;
    }
}

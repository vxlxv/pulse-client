package dev.pulse.client.modules.extra;

final class JumpCounterLogic {
    /** A jump starts with 0.42; after the first tick 0.33 of it is left. */
    private static final double JUMP = 0.3;

    private JumpCounterLogic() { }

    static boolean shouldCount(boolean wasGrounded, boolean grounded, double upwardMotion,
                                boolean jumpHeld, boolean inWater, boolean climbing, boolean flying) {
        if (!jumpHeld || grounded || !wasGrounded || inWater || climbing || flying) return false;
        return upwardMotion >= JUMP;
    }
}

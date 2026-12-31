package dev.pulse.client.render;

import net.minecraft.util.ARGB;
import org.joml.Vector3fc;

import java.util.function.IntUnaryOperator;

/** Lets modules that work with packed colours change the game's colour vectors. */
public final class Tints {
    private Tints() { }

    public static Vector3fc apply(Vector3fc color, IntUnaryOperator change) {
        int before = ARGB.colorFromVector3f(color);
        int after = change.applyAsInt(before);
        // An unchanged colour keeps its full precision.
        return after == before ? color : ARGB.vector3fFromRGB24(after);
    }
}

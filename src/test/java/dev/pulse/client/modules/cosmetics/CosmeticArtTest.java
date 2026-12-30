package dev.pulse.client.modules.cosmetics;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CosmeticArtTest {
    private static int[] pixels(BufferedImage image) { return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth()); }

    @Test void everyDesignIsDifferentAndLeavesNoHoles() {
        Set<Integer> seen = new HashSet<>();
        for (String design : CosmeticArt.CAPES) {
            int[] cape = pixels(CosmeticArt.capePreview(design, 0xFF8B5CFF, 0xFF22D3EE, true));
            assertTrue(Arrays.stream(cape).allMatch(pixel -> pixel >>> 24 == 255), design);
            assertTrue(seen.add(Arrays.hashCode(cape)), design);
        }
        for (String design : CosmeticArt.BANDANAS) {
            int[] cloth = pixels(CosmeticArt.bandanaPreview(design, 0xFF8B5CFF, 0xFF22D3EE));
            assertTrue(Arrays.stream(cloth).allMatch(pixel -> pixel >>> 24 == 255), design);
            assertTrue(seen.add(Arrays.hashCode(cloth)), design);
        }
        assertEquals(24, seen.size());
    }

    @Test void ownColoursAreUsedAndTheCrownOfTheHeadStaysFree() {
        BufferedImage cloth = CosmeticArt.bandana(CosmeticArt.CUSTOM, 0xFFFF0000, 0xFFFF0000);
        assertEquals(0xFFFF0000, cloth.getRGB(12 * 8, 9 * 8));
        assertEquals(0, cloth.getRGB(12 * 8, 4 * 8) >>> 24);
        assertEquals(0, cloth.getRGB(12 * 8, 14 * 8) >>> 24);
    }
}

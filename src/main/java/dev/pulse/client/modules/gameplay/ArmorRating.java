package dev.pulse.client.modules.gameplay;

/** How protective one piece of armour is. */
final class ArmorRating {
    private static final int NEARLY_BROKEN = 10;

    private final double protection;
    private final int otherEnchantments;
    private final int durability;

    /**
     * @param points armour points
     * @param protectionLevel level of the general Protection enchantment
     * @param otherEnchantments sum of all other enchantment levels
     */
    ArmorRating(int points, int protectionLevel, int otherEnchantments, int durability) {
        // One armour point blocks 4 %. A protection factor blocks 4 % too, and averages 75 % of its value.
        double factor = protectionLevel == 0 ? 0 : Math.floor((6 + protectionLevel * protectionLevel) / 3.0 * 0.75);
        this.protection = points + factor * 0.75;
        this.otherEnchantments = otherEnchantments;
        this.durability = durability;
    }

    /**
     * Whether swapping is worth it. Durability only counts once the worn piece is about to break; otherwise two equal
     * pieces would be swapped back and forth after every hit.
     */
    boolean isBetterThan(ArmorRating worn) {
        if (worn == null) return true;
        if (Math.abs(protection - worn.protection) > 1e-6) return protection > worn.protection;
        if (otherEnchantments != worn.otherEnchantments) return otherEnchantments > worn.otherEnchantments;
        return worn.durability <= NEARLY_BROKEN && durability > NEARLY_BROKEN;
    }
}

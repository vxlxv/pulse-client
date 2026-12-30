package dev.pulse.client.modules.gameplay;

/** How protective one piece of armour is. */
final class ArmorRating {
    private static final int NEARLY_BROKEN = 10;

    private final double protection;
    private final int otherEnchantments;
    private final int durability;

    /**
     * @param points armour points
     * @param toughness how well the points hold against strong hits
     * @param protectionLevel level of the general Protection enchantment
     * @param otherEnchantments sum of all other enchantment levels
     */
    ArmorRating(double points, double toughness, int protectionLevel, int otherEnchantments, int durability) {
        // One armour point and one level of Protection block 4 % each. Against a strong hit, four points of toughness save about one armour point.
        this.protection = points + toughness / 4 + protectionLevel;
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

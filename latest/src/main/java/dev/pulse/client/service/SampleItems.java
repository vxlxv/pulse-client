package dev.pulse.client.service;

import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.world.item.Items;

/** Items for the examples in the HUD editor. */
public final class SampleItems {
    private SampleItems() { }

    /** Call before items are created without a world. The game only gives items their properties when one is loaded and replaces these ones then. */
    public static void prepare() {
        if (Items.STONE.builtInRegistryHolder().areComponentsBound()) return;
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createWorldLookup()).forEach(DataComponentInitializers.PendingComponents::apply);
    }
}

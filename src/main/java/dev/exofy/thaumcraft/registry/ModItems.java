package dev.exofy.thaumcraft.registry;

import dev.exofy.thaumcraft.ThaumcraftReborn;
import dev.exofy.thaumcraft.item.ThaumometerItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModItems {
    public static final Item THAUMOMETER = Registry.register(
            Registries.ITEM,
            ThaumcraftReborn.id("thaumometer"),
            new ThaumometerItem(new Item.Settings().maxCount(1).maxDamage(128))
    );

    private ModItems() {
    }

    public static void initialize() {
        ThaumcraftReborn.LOGGER.info("Registered Thaumometer.");
    }
}

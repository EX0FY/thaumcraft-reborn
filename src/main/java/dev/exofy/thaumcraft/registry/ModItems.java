package dev.exofy.thaumcraft.registry;

import dev.exofy.thaumcraft.ThaumcraftReborn;
import dev.exofy.thaumcraft.item.ThaumometerItem;
import dev.exofy.thaumcraft.item.ThaumonomiconItem;
import dev.exofy.thaumcraft.block.ResearchTableBlock;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public final class ModItems {
    public static final Item THAUMOMETER = Registry.register(
            Registries.ITEM, ThaumcraftReborn.id("thaumometer"),
            new ThaumometerItem(new Item.Settings().maxCount(1).maxDamage(128)));

    public static final Item THAUMONOMICON = Registry.register(Registries.ITEM, ThaumcraftReborn.id("thaumonomicon"), new ThaumonomiconItem(new Item.Settings().maxCount(1)));
    public static final Block ARCANE_WORKBENCH = registerBlock("arcane_workbench", Blocks.OAK_PLANKS);
    public static final Block RESEARCH_TABLE = Registry.register(Registries.BLOCK, ThaumcraftReborn.id("research_table"),
            new ResearchTableBlock(AbstractBlock.Settings.copy(Blocks.SPRUCE_PLANKS).strength(2.5f)));
    static {
        Registry.register(Registries.ITEM, ThaumcraftReborn.id("research_table"),
                new BlockItem(RESEARCH_TABLE, new Item.Settings()));
    }
    public static final Block CRUCIBLE = registerBlock("crucible", Blocks.CAULDRON);

    public static final ItemGroup THAUMCRAFT_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            ThaumcraftReborn.id("thaumcraft"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(THAUMONOMICON))
                    .displayName(Text.translatable("itemGroup.thaumcraft_reborn.thaumcraft"))
                    .entries((context, entries) -> {
                        entries.add(THAUMONOMICON);
                        entries.add(THAUMOMETER);
                        entries.add(ARCANE_WORKBENCH);
                        entries.add(RESEARCH_TABLE);
                        entries.add(CRUCIBLE);
                    })
                    .build());

    private ModItems() {
    }

    private static Item registerItem(String name) {
        return Registry.register(Registries.ITEM, ThaumcraftReborn.id(name), new Item(new Item.Settings()));
    }

    private static Block registerBlock(String name, Block copy) {
        Block block = Registry.register(Registries.BLOCK, ThaumcraftReborn.id(name),
                new Block(AbstractBlock.Settings.copy(copy).strength(2.5f)));
        Registry.register(Registries.ITEM, ThaumcraftReborn.id(name), new BlockItem(block, new Item.Settings()));
        return block;
    }

    public static void initialize() {
        ThaumcraftReborn.LOGGER.info("Registered Thaumcraft creative tab and starter content.");
    }
}

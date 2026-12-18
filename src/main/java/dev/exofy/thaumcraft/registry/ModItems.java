package dev.exofy.thaumcraft.registry;

import dev.exofy.thaumcraft.ThaumcraftReborn;
import dev.exofy.thaumcraft.item.ThaumometerItem;
import dev.exofy.thaumcraft.item.ThaumonomiconItem;
import dev.exofy.thaumcraft.item.WandItem;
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

    public static final Item WAND_ROD_WOOD = registerItem("wand_rod_wood");
    public static final Item WAND_ROD_GREATWOOD = registerItem("wand_rod_greatwood");
    public static final Item WAND_ROD_SILVERWOOD = registerItem("wand_rod_silverwood");
    public static final Item WAND_CAP_IRON = registerItem("wand_cap_iron");
    public static final Item WAND_CAP_GOLD = registerItem("wand_cap_gold");
    public static final Item THAUMIUM_INGOT = registerItem("thaumium_ingot");
    public static final Item WAND_CAP_THAUMIUM = registerItem("wand_cap_thaumium");
    public static final Item WAND_WOOD_IRON = Registry.register(Registries.ITEM, ThaumcraftReborn.id("wand_wood_iron"),
            new WandItem(new Item.Settings(), 25, 2));
    public static final Item WAND_GREATWOOD_GOLD = Registry.register(Registries.ITEM, ThaumcraftReborn.id("wand_greatwood_gold"),
            new WandItem(new Item.Settings(), 50, 3));
    public static final Item WAND_SILVERWOOD_THAUMIUM = Registry.register(Registries.ITEM, ThaumcraftReborn.id("wand_silverwood_thaumium"),
            new WandItem(new Item.Settings(), 100, 5));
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
                        entries.add(WAND_ROD_WOOD);
                        entries.add(WAND_ROD_GREATWOOD);
                        entries.add(WAND_ROD_SILVERWOOD);
                        entries.add(WAND_CAP_IRON);
                        entries.add(WAND_CAP_GOLD);
                        entries.add(THAUMIUM_INGOT);
                        entries.add(WAND_CAP_THAUMIUM);
                        entries.add(WAND_WOOD_IRON);
                        entries.add(WAND_GREATWOOD_GOLD);
                        entries.add(WAND_SILVERWOOD_THAUMIUM);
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

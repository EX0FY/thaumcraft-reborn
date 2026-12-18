package dev.exofy.thaumcraft.research;

import dev.exofy.thaumcraft.aspect.Aspect;
import dev.exofy.thaumcraft.aspect.AspectRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.Identifier;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Initial, deliberately small block scan catalogue.
 *
 * These mappings are implementation data, not a claim of full Thaumcraft 4.1
 * item-aspect parity. They are isolated here for later data-driven correction.
 */
public final class ScanCatalog {
    private static final Map<Block, Identifier> BLOCK_ASPECTS = new LinkedHashMap<>();

    private ScanCatalog() {
    }

    public static void initialize() {
        add(Blocks.STONE, "terra");
        add(Blocks.COBBLESTONE, "terra");
        add(Blocks.DIRT, "terra");
        add(Blocks.GRASS_BLOCK, "herba");
        add(Blocks.OAK_LOG, "arbor");
        add(Blocks.OAK_PLANKS, "arbor");
        add(Blocks.OAK_LEAVES, "herba");
        add(Blocks.GLASS, "vitreus");
        add(Blocks.IRON_BLOCK, "metallum");
        add(Blocks.GOLD_BLOCK, "lucrum");
        add(Blocks.WATER, "aqua");
        add(Blocks.LAVA, "ignis");
        add(Blocks.CRAFTING_TABLE, "fabrico");
        add(Blocks.FURNACE, "ignis");
        add(Blocks.BOOKSHELF, "cognitio");
    }

    public static Identifier get(Block block) {
        return BLOCK_ASPECTS.get(block);
    }

    public static Map<Block, Identifier> view() {
        return Collections.unmodifiableMap(BLOCK_ASPECTS);
    }

    private static void add(Block block, String aspectPath) {
        Identifier id = AspectRegistry.id(aspectPath);
        Aspect aspect = AspectRegistry.get(id);
        if (aspect == null) {
            throw new IllegalStateException("Unknown scan aspect: " + id);
        }
        BLOCK_ASPECTS.put(block, id);
    }
}

package dev.exofy.thaumcraft;

import dev.exofy.thaumcraft.aspect.AspectRegistry;
import dev.exofy.thaumcraft.registry.ModItems;
import dev.exofy.thaumcraft.research.ScanCatalog;
import dev.exofy.thaumcraft.research.ResearchRegistry;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entry point for Thaumcraft Reborn.
 */
public final class ThaumcraftReborn implements ModInitializer {
    public static final String MOD_ID = "thaumcraft_reborn";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        AspectRegistry.initialize();
        ScanCatalog.initialize();
        ResearchRegistry.initialize();
        ModItems.initialize();
        LOGGER.info("Thaumcraft Reborn {} initialized.", "0.2.0");
    }
}

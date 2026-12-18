package dev.exofy.thaumcraft;

import dev.exofy.thaumcraft.aspect.AspectRegistry;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entry point for Thaumcraft Reborn.
 */
public final class ThaumcraftReborn implements ModInitializer {
    public static final String MOD_ID = "thaumcraft_reborn";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        AspectRegistry.initialize();
        LOGGER.info("Thaumcraft Reborn {} initialized.", "0.1.0");
    }
}

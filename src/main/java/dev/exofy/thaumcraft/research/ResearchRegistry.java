package dev.exofy.thaumcraft.research;

import dev.exofy.thaumcraft.ThaumcraftReborn;
import net.minecraft.util.Identifier;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Small, data-oriented foundation for the Thaumonomicon research tree.
 * Entries are intentionally kept separate from player progress.
 */
public final class ResearchRegistry {
    public record Research(Identifier id, String category, String titleKey, String descriptionKey) {}

    public static final Identifier FIRST_SCAN = ThaumcraftReborn.id("first_scan");
    public static final Identifier PRIMAL_ASPECTS = ThaumcraftReborn.id("primal_aspects");

    private static final Map<Identifier, Research> ENTRIES = new LinkedHashMap<>();

    private ResearchRegistry() {}

    public static void initialize() {
        register(new Research(FIRST_SCAN, "basics",
                "research.thaumcraft_reborn.first_scan.title",
                "research.thaumcraft_reborn.first_scan.description"));
        register(new Research(PRIMAL_ASPECTS, "basics",
                "research.thaumcraft_reborn.primal_aspects.title",
                "research.thaumcraft_reborn.primal_aspects.description"));
    }

    private static void register(Research research) {
        if (ENTRIES.putIfAbsent(research.id(), research) != null) {
            throw new IllegalStateException("Duplicate research: " + research.id());
        }
    }

    public static Research get(Identifier id) {
        return ENTRIES.get(id);
    }

    public static Collection<Research> entries() {
        return java.util.Collections.unmodifiableCollection(ENTRIES.values());
    }
}

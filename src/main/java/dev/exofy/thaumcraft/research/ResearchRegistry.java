package dev.exofy.thaumcraft.research;

import dev.exofy.thaumcraft.ThaumcraftReborn;
import net.minecraft.util.Identifier;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Data-driven research nodes displayed by the Thaumonomicon's research tree. */
public final class ResearchRegistry {
    public record Research(Identifier id, String category, String titleKey,
                           String descriptionKey, String parentId, int gridX, int gridY) {}

    public static final Identifier FIRST_SCAN = ThaumcraftReborn.id("first_scan");
    public static final Identifier PRIMAL_ASPECTS = ThaumcraftReborn.id("primal_aspects");

    private static final Map<Identifier, Research> ENTRIES = new LinkedHashMap<>();

    private ResearchRegistry() {}

    public static void initialize() {
        register(FIRST_SCAN, "basics", "first_scan", "", 0, 0);
        register(PRIMAL_ASPECTS, "basics", "primal_aspects", FIRST_SCAN.toString(), 1, 1);
        register(ThaumcraftReborn.id("arcane_workbench"), "artifice", "arcane_workbench",
                PRIMAL_ASPECTS.toString(), 0, 2);
        register(ThaumcraftReborn.id("crucible"), "alchemy", "crucible",
                PRIMAL_ASPECTS.toString(), 2, 2);
        register(ThaumcraftReborn.id("infusion"), "alchemy", "infusion",
                ThaumcraftReborn.id("crucible").toString(), 2, 3);
        register(ThaumcraftReborn.id("golemancy"), "artifice", "golemancy",
                ThaumcraftReborn.id("arcane_workbench").toString(), 0, 3);
    }

    private static void register(Identifier id, String category, String key,
                                 String parentId, int gridX, int gridY) {
        Research research = new Research(id, category,
                "research.thaumcraft_reborn." + key + ".title",
                "research.thaumcraft_reborn." + key + ".description",
                parentId, gridX, gridY);
        if (ENTRIES.putIfAbsent(id, research) != null) {
            throw new IllegalStateException("Duplicate research: " + id);
        }
    }

    public static Research get(Identifier id) { return ENTRIES.get(id); }

    public static Collection<Research> entries() {
        return Collections.unmodifiableCollection(ENTRIES.values());
    }
}

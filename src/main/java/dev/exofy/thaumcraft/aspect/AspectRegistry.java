package dev.exofy.thaumcraft.aspect;

import dev.exofy.thaumcraft.ThaumcraftReborn;
import net.minecraft.util.Identifier;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Canonical registry for the 48 classic Thaumcraft 4 aspects.
 *
 * Compound aspect definitions follow the published Thaumcraft 4 aspect
 * catalogue. Exact 4.1 parity remains subject to build-specific verification.
 */
public final class AspectRegistry {
    private static final Map<Identifier, Aspect> ASPECTS = new LinkedHashMap<>();
    private static boolean initialized;

    public static final Aspect AIR = primal("aer", 0xFFFF7E);
    public static final Aspect EARTH = primal("terra", 0x56C000);
    public static final Aspect FIRE = primal("ignis", 0xFF5A01);
    public static final Aspect WATER = primal("aqua", 0x3CD4FC);
    public static final Aspect ORDER = primal("ordo", 0xD5D4EC);
    public static final Aspect ENTROPY = primal("perditio", 0x404040);

    private AspectRegistry() {
    }

    public static void initialize() {
        if (initialized) return;
        initialized = true;

        // Tier 1: combinations of primal aspects.
        compound("vacuos", 0x888888, AIR, ENTROPY);
        compound("lux", 0xFFFFC0, AIR, FIRE);
        compound("tempestas", 0xFFFFFF, AIR, WATER);
        compound("motus", 0xC0C0C0, AIR, ORDER);
        compound("gelum", 0xE1FFFF, FIRE, ENTROPY);
        compound("vitreus", 0x80FFFF, EARTH, ORDER);
        compound("victus", 0xDE0005, WATER, EARTH);
        compound("venenum", 0x80A000, WATER, ENTROPY);
        compound("potentia", 0xC0FFFF, ORDER, FIRE);
        compound("permutatio", 0x578357, ENTROPY, ORDER);

        // Tier 2 and later: compound aspects.
        compound("metallum", 0xB5B5CD, EARTH, getRequired("vitreus"));
        compound("mortuus", 0x6A0005, getRequired("victus"), ENTROPY);
        compound("volatus", 0xE7E7D7, AIR, getRequired("motus"));
        compound("tenebrae", 0x222222, getRequired("vacuos"), getRequired("lux"));
        compound("sano", 0xFF8080, getRequired("victus"), ORDER);
        compound("iter", 0xE0E0E0, getRequired("motus"), EARTH);
        compound("praecantatio", 0x800080, getRequired("vacuos"), getRequired("potentia"));
        compound("limus", 0x80A000, getRequired("victus"), WATER);
        compound("herba", 0x00A000, getRequired("victus"), EARTH);
        compound("bestia", 0x9F6409, getRequired("motus"), getRequired("victus"));
        compound("fames", 0x9A0305, getRequired("victus"), getRequired("vacuos"));
        compound("vinculum", 0x9E9E9E, getRequired("motus"), ENTROPY);
        compound("spiritus", 0xEBEBFB, getRequired("victus"), getRequired("mortuus"));
        compound("alienis", 0x805080, getRequired("vacuos"), getRequired("tenebrae"));
        compound("auram", 0xFFC0FF, getRequired("praecantatio"), AIR);
        compound("vitium", 0x800080, getRequired("praecantatio"), ENTROPY);
        compound("arbor", 0x806000, AIR, getRequired("herba"));
        compound("corpus", 0xE0A0A0, getRequired("mortuus"), getRequired("bestia"));
        compound("exanimis", 0x404040, getRequired("motus"), getRequired("mortuus"));
        compound("cognitio", 0xFFC080, FIRE, getRequired("spiritus"));
        compound("sensus", 0x80C0FF, AIR, getRequired("spiritus"));
        compound("humanus", 0xD08050, getRequired("bestia"), getRequired("cognitio"));
        compound("messis", 0xE0C000, getRequired("herba"), getRequired("humanus"));
        compound("perf odio".replace(" ", ""), 0xC0A060, getRequired("humanus"), EARTH);
        compound("instrumentum", 0xC0A060, getRequired("humanus"), ORDER);
        compound("lucrum", 0xD4AF37, getRequired("humanus"), getRequired("fames"));
        compound("meto", 0xC0A000, getRequired("messis"), getRequired("instrumentum"));
        compound("telum", 0xC05050, getRequired("instrumentum"), FIRE);
        compound("tutamen", 0xA0A0C0, getRequired("instrumentum"), EARTH);
        compound("fabrico", 0xB08050, getRequired("humanus"), getRequired("instrumentum"));
        compound("pannus", 0xD0B0B0, getRequired("instrumentum"), getRequired("bestia"));
        compound("machina", 0x808080, getRequired("motus"), getRequired("instrumentum"));

        ThaumcraftReborn.LOGGER.info("Registered {} aspects and {} combinations.",
                ASPECTS.size(), AspectCombinationRegistry.all().size());
    }

    private static Aspect primal(String path, int color) {
        return register(new Aspect(id(path), color, true));
    }

    private static Aspect compound(String path, int color, Aspect first, Aspect second) {
        Aspect result = register(new Aspect(id(path), color, false));
        AspectCombinationRegistry.register(first.id(), second.id(), result.id());
        return result;
    }

    private static Aspect getRequired(String path) {
        Aspect aspect = get(id(path));
        if (aspect == null) {
            throw new IllegalStateException("Missing prerequisite aspect: " + path);
        }
        return aspect;
    }

    public static Aspect register(Aspect aspect) {
        Aspect previous = ASPECTS.putIfAbsent(aspect.id(), aspect);
        if (previous != null) {
            throw new IllegalStateException("Duplicate aspect id: " + aspect.id());
        }
        return aspect;
    }

    public static Aspect get(Identifier id) {
        return ASPECTS.get(id);
    }

    public static Collection<Aspect> all() {
        return Collections.unmodifiableCollection(ASPECTS.values());
    }

    public static Map<Identifier, Aspect> view() {
        return Collections.unmodifiableMap(ASPECTS);
    }

    public static Identifier id(String path) {
        return new Identifier(ThaumcraftReborn.MOD_ID, path);
    }
}

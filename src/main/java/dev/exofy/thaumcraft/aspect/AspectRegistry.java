package dev.exofy.thaumcraft.aspect;

import dev.exofy.thaumcraft.ThaumcraftReborn;
import net.minecraft.util.Identifier;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Central registry for primal and compound aspects.
 *
 * Compound recipes will be populated from verified Thaumcraft 4.1 data.
 * No unverified combinations are registered in the foundation release.
 */
public final class AspectRegistry {
    private static final Map<Identifier, Aspect> ASPECTS = new LinkedHashMap<>();
    private static boolean initialized;

    public static final Aspect AIR = registerPrimal("aer", 0xFFFF7E);
    public static final Aspect EARTH = registerPrimal("terra", 0x56C000);
    public static final Aspect FIRE = registerPrimal("ignis", 0xFF5A01);
    public static final Aspect WATER = registerPrimal("aqua", 0x3CD4FC);
    public static final Aspect ORDER = registerPrimal("ordo", 0xD5D4EC);
    public static final Aspect ENTROPY = registerPrimal("perditio", 0x404040);

    private AspectRegistry() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;
        ThaumcraftReborn.LOGGER.info("Registered {} primal aspects.", ASPECTS.size());
    }

    private static Aspect registerPrimal(String path, int color) {
        return register(new Aspect(id(path), color, true));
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

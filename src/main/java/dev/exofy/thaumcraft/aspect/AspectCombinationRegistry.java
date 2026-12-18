package dev.exofy.thaumcraft.aspect;

import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Stores the canonical aspect-combination graph.
 *
 * The graph is used by research path validation and aspect decomposition.
 * It does not represent essentia centrifuging or research-point storage.
 */
public final class AspectCombinationRegistry {
    private static final Map<Pair, AspectCombination> COMBINATIONS = new LinkedHashMap<>();

    private AspectCombinationRegistry() {
    }

    public static AspectCombination register(Identifier first, Identifier second, Identifier result) {
        if (AspectRegistry.get(first) == null || AspectRegistry.get(second) == null
                || AspectRegistry.get(result) == null) {
            throw new IllegalArgumentException("All aspects must be registered before their combination");
        }

        AspectCombination combination = AspectCombination.of(first, second, result);
        Pair key = new Pair(combination.first(), combination.second());
        AspectCombination previous = COMBINATIONS.putIfAbsent(key, combination);
        if (previous != null) {
            throw new IllegalStateException("Duplicate aspect combination: " + key);
        }
        return combination;
    }

    public static Optional<Aspect> combine(Identifier first, Identifier second) {
        AspectCombination combination = COMBINATIONS.get(Pair.of(first, second));
        return combination == null ? Optional.empty() : Optional.ofNullable(AspectRegistry.get(combination.result()));
    }

    public static List<AspectCombination> all() {
        return Collections.unmodifiableList(new ArrayList<>(COMBINATIONS.values()));
    }

    public static List<AspectCombination> involving(Identifier aspect) {
        List<AspectCombination> result = new ArrayList<>();
        for (AspectCombination combination : COMBINATIONS.values()) {
            if (combination.first().equals(aspect) || combination.second().equals(aspect)
                    || combination.result().equals(aspect)) {
                result.add(combination);
            }
        }
        return Collections.unmodifiableList(result);
    }

    private record Pair(Identifier first, Identifier second) {
        private Pair {
            if (first.compareTo(second) > 0) {
                Identifier swap = first;
                first = second;
                second = swap;
            }
        }

        private static Pair of(Identifier first, Identifier second) {
            return new Pair(first, second);
        }
    }
}

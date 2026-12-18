package dev.exofy.thaumcraft.aspect;

import net.minecraft.util.Identifier;

/**
 * A recipe combining two aspects into one compound aspect.
 * Inputs are canonicalized so A+B and B+A represent the same recipe.
 */
public record AspectCombination(Identifier first, Identifier second, Identifier result) {
    public AspectCombination {
        if (first == null || second == null || result == null) {
            throw new IllegalArgumentException("Aspect combination values cannot be null");
        }
        if (first.compareTo(second) > 0) {
            Identifier swap = first;
            first = second;
            second = swap;
        }
        if (first.equals(second)) {
            throw new IllegalArgumentException("An aspect cannot be combined with itself");
        }
    }

    public static AspectCombination of(Identifier first, Identifier second, Identifier result) {
        return new AspectCombination(first, second, result);
    }
}

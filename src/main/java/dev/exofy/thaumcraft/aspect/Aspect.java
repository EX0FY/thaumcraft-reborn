package dev.exofy.thaumcraft.aspect;

import net.minecraft.util.Identifier;

/**
 * Immutable definition of a Thaumcraft aspect.
 *
 * @param id       namespaced identifier
 * @param color    RGB display color
 * @param primal   whether this is one of the six primal aspects
 */
public record Aspect(Identifier id, int color, boolean primal) {
    public Aspect {
        if (id == null) {
            throw new IllegalArgumentException("Aspect id cannot be null");
        }
        color &= 0xFFFFFF;
    }

    public String translationKey() {
        return "aspect." + id.getNamespace() + "." + id.getPath();
    }
}

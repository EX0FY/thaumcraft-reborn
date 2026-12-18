package dev.exofy.thaumcraft.aspect;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.Identifier;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Mutable collection of aspect amounts.
 *
 * This is a data container only: it does not convert aspects into Vis,
 * essentia or research points.
 */
public final class AspectContainer {
    private static final String NBT_ENTRIES = "Aspects";
    private static final String NBT_ID = "Id";
    private static final String NBT_AMOUNT = "Amount";

    private final Map<Identifier, Integer> amounts = new LinkedHashMap<>();

    public int get(Identifier aspectId) {
        return amounts.getOrDefault(aspectId, 0);
    }

    public boolean isEmpty() {
        return amounts.isEmpty();
    }

    public int size() {
        return amounts.size();
    }

    public Map<Identifier, Integer> view() {
        return Collections.unmodifiableMap(amounts);
    }

    public void add(Identifier aspectId, int amount) {
        requireKnownAspect(aspectId);
        if (amount <= 0) {
            throw new IllegalArgumentException("Aspect amount must be positive");
        }
        amounts.merge(aspectId, amount, Math::addExact);
    }

    public boolean remove(Identifier aspectId, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Aspect amount must be positive");
        }
        int current = get(aspectId);
        if (current < amount) {
            return false;
        }
        if (current == amount) {
            amounts.remove(aspectId);
        } else {
            amounts.put(aspectId, current - amount);
        }
        return true;
    }

    public void clear() {
        amounts.clear();
    }

    public NbtCompound toNbt() {
        NbtCompound root = new NbtCompound();
        NbtList entries = new NbtList();
        for (Map.Entry<Identifier, Integer> entry : amounts.entrySet()) {
            NbtCompound element = new NbtCompound();
            element.putString(NBT_ID, entry.getKey().toString());
            element.putInt(NBT_AMOUNT, entry.getValue());
            entries.add(element);
        }
        root.put(NBT_ENTRIES, entries);
        return root;
    }

    public static AspectContainer fromNbt(NbtCompound root) {
        AspectContainer container = new AspectContainer();
        if (!root.contains(NBT_ENTRIES, NbtElement.LIST_TYPE)) {
            return container;
        }

        NbtList entries = root.getList(NBT_ENTRIES, NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < entries.size(); i++) {
            NbtCompound element = entries.getCompound(i);
            Identifier id = Identifier.tryParse(element.getString(NBT_ID));
            int amount = element.getInt(NBT_AMOUNT);
            if (id != null && amount > 0 && AspectRegistry.get(id) != null) {
                container.amounts.merge(id, amount, Math::addExact);
            }
        }
        return container;
    }

    private static void requireKnownAspect(Identifier aspectId) {
        if (aspectId == null || AspectRegistry.get(aspectId) == null) {
            throw new IllegalArgumentException("Unknown aspect: " + aspectId);
        }
    }
}

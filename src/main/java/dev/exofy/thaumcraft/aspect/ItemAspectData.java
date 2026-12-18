package dev.exofy.thaumcraft.aspect;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.Identifier;

/**
 * Reads and writes aspect composition stored on ItemStacks.
 *
 * Aspect visibility and player scanning knowledge are deliberately separate
 * systems and will be implemented by the scanning milestone.
 */
public final class ItemAspectData {
    private static final String ROOT_KEY = "ThaumcraftReborn";

    private ItemAspectData() {
    }

    public static AspectContainer get(ItemStack stack) {
        NbtCompound root = stack.getNbt();
        if (root == null || !root.contains(ROOT_KEY, NbtElement.COMPOUND_TYPE)) {
            return new AspectContainer();
        }
        return AspectContainer.fromNbt(root.getCompound(ROOT_KEY));
    }

    public static void set(ItemStack stack, AspectContainer aspects) {
        if (stack.isEmpty()) {
            return;
        }
        if (aspects == null || aspects.isEmpty()) {
            remove(stack);
            return;
        }
        stack.getOrCreateNbt().put(ROOT_KEY, aspects.toNbt());
    }

    public static void add(ItemStack stack, Identifier aspectId, int amount) {
        AspectContainer aspects = get(stack);
        aspects.add(aspectId, amount);
        set(stack, aspects);
    }

    public static boolean remove(ItemStack stack, Identifier aspectId, int amount) {
        AspectContainer aspects = get(stack);
        if (!aspects.remove(aspectId, amount)) {
            return false;
        }
        set(stack, aspects);
        return true;
    }

    public static void remove(ItemStack stack) {
        NbtCompound root = stack.getNbt();
        if (root == null) {
            return;
        }
        root.remove(ROOT_KEY);
        if (root.isEmpty()) {
            stack.setNbt(null);
        }
    }
}

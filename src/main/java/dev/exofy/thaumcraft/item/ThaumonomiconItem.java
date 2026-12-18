package dev.exofy.thaumcraft.item;

import dev.exofy.thaumcraft.network.ThaumonomiconNetworking;
import dev.exofy.thaumcraft.research.ThaumcraftKnowledgeState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Opens the Thaumonomicon's client-side research journal with server-owned progress. */
public final class ThaumonomiconItem extends Item {
    public ThaumonomiconItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && world instanceof ServerWorld serverWorld
                && user instanceof ServerPlayerEntity serverPlayer) {
            ThaumcraftKnowledgeState knowledge = ThaumcraftKnowledgeState.get(serverWorld);
            ThaumonomiconNetworking.open(serverPlayer, knowledge);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}

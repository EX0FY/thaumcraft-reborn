package dev.exofy.thaumcraft.item;

import dev.exofy.thaumcraft.aspect.Aspect;
import dev.exofy.thaumcraft.aspect.AspectRegistry;
import dev.exofy.thaumcraft.research.Research;
import dev.exofy.thaumcraft.research.ResearchRegistry;
import dev.exofy.thaumcraft.research.ThaumcraftKnowledgeState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * Early Thaumonomicon interaction. Presents the player's persisted research
 * and aspect discoveries; a graphical research tree will replace this listing.
 */
public final class ThaumonomiconItem extends Item {
    public ThaumonomiconItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) {
            return TypedActionResult.success(stack);
        }
        if (!(world instanceof ServerWorld serverWorld)) {
            return TypedActionResult.pass(stack);
        }

        ThaumcraftKnowledgeState knowledge = ThaumcraftKnowledgeState.get(serverWorld);
        user.sendMessage(Text.translatable("message.thaumcraft_reborn.thaumonomicon.header")
                .formatted(Formatting.DARK_PURPLE, Formatting.BOLD), false);

        boolean hasResearch = false;
        for (Research research : ResearchRegistry.entries()) {
            if (knowledge.hasResearch(user.getUuid(), research.id())) {
                user.sendMessage(Text.literal("• ").formatted(Formatting.GOLD)
                        .append(Text.translatable(research.titleKey()).formatted(Formatting.YELLOW)), false);
                hasResearch = true;
            }
        }
        if (!hasResearch) {
            user.sendMessage(Text.translatable("message.thaumcraft_reborn.thaumonomicon.no_research")
                    .formatted(Formatting.GRAY), false);
        }

        user.sendMessage(Text.translatable("message.thaumcraft_reborn.thaumonomicon.aspects",
                knowledge.knownBy(user.getUuid()).size(), AspectRegistry.all().size())
                .formatted(Formatting.AQUA), false);
        for (Aspect aspect : AspectRegistry.all()) {
            if (knowledge.knows(user.getUuid(), aspect.id())) {
                user.sendMessage(Text.literal("• ").formatted(Formatting.DARK_AQUA)
                        .append(Text.translatable(aspect.translationKey()).formatted(Formatting.GRAY)), false);
            }
        }
        return TypedActionResult.success(stack);
    }
}

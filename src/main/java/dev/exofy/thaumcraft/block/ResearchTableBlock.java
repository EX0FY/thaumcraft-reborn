package dev.exofy.thaumcraft.block;

import dev.exofy.thaumcraft.aspect.AspectRegistry;
import dev.exofy.thaumcraft.research.ResearchRegistry;
import dev.exofy.thaumcraft.research.ThaumcraftKnowledgeState;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * First functional research-table pass: turns the first successful scan into
 * the introductory primal-aspect research entry.
 */
public final class ResearchTableBlock extends Block {
    public ResearchTableBlock(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos,
                              PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }
        if (!(world instanceof ServerWorld serverWorld)) {
            return ActionResult.PASS;
        }

        ThaumcraftKnowledgeState knowledge = ThaumcraftKnowledgeState.get(serverWorld);
        if (!knowledge.hasResearch(player.getUuid(), ResearchRegistry.FIRST_SCAN)) {
            player.sendMessage(Text.translatable("message.thaumcraft_reborn.research_table.need_scan")
                    .formatted(Formatting.GRAY), true);
            return ActionResult.CONSUME;
        }

        if (knowledge.unlockResearch(player.getUuid(), ResearchRegistry.PRIMAL_ASPECTS)) {
            player.sendMessage(Text.translatable("message.thaumcraft_reborn.research.unlocked",
                    Text.translatable("research.thaumcraft_reborn.primal_aspects.title"))
                    .formatted(Formatting.LIGHT_PURPLE), false);
            player.sendMessage(Text.translatable("message.thaumcraft_reborn.research_table.aspect_count",
                    knowledge.knownBy(player.getUuid()).size(), AspectRegistry.all().size())
                    .formatted(Formatting.GRAY), false);
        } else {
            player.sendMessage(Text.translatable("message.thaumcraft_reborn.research_table.already_studied")
                    .formatted(Formatting.GRAY), true);
        }
        return ActionResult.CONSUME;
    }
}

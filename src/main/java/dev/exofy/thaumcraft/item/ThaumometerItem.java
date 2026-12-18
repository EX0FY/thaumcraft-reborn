package dev.exofy.thaumcraft.item;

import dev.exofy.thaumcraft.aspect.Aspect;
import dev.exofy.thaumcraft.aspect.AspectRegistry;
import dev.exofy.thaumcraft.research.ScanCatalog;
import dev.exofy.thaumcraft.research.ResearchRegistry;
import dev.exofy.thaumcraft.research.ThaumcraftKnowledgeState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * First functional Thaumometer iteration: scan supported blocks by using
 * the tool on them. Visual ray tracing and the original scanning animation
 * are planned for a later client-side pass.
 */
public final class ThaumometerItem extends Item {
    public ThaumometerItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        PlayerEntity player = context.getPlayer();
        if (player == null) {
            return ActionResult.PASS;
        }

        if (world.isClient) {
            return ActionResult.SUCCESS;
        }

        if (!(world instanceof ServerWorld serverWorld)) {
            return ActionResult.PASS;
        }

        var aspectId = ScanCatalog.get(world.getBlockState(context.getBlockPos()).getBlock());
        if (aspectId == null) {
            player.sendMessage(Text.translatable("message.thaumcraft_reborn.scan.no_aspects")
                    .formatted(Formatting.GRAY), true);
            return ActionResult.CONSUME;
        }

        ThaumcraftKnowledgeState knowledge = ThaumcraftKnowledgeState.get(serverWorld);
        if (!knowledge.discover(player.getUuid(), aspectId)) {
            player.sendMessage(Text.translatable("message.thaumcraft_reborn.scan.already_known")
                    .formatted(Formatting.GRAY), true);
            return ActionResult.CONSUME;
        }

        Aspect aspect = AspectRegistry.get(aspectId);
        player.sendMessage(Text.translatable("message.thaumcraft_reborn.scan.discovered",
                Text.translatable(aspect.translationKey())).formatted(Formatting.GOLD), false);

        if (knowledge.unlockResearch(player.getUuid(), ResearchRegistry.FIRST_SCAN)) {
            player.sendMessage(Text.translatable("message.thaumcraft_reborn.research.unlocked",
                    Text.translatable("research.thaumcraft_reborn.first_scan.title"))
                    .formatted(Formatting.LIGHT_PURPLE), false);
        }
        return ActionResult.CONSUME;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        return TypedActionResult.pass(user.getStackInHand(hand));
    }
}

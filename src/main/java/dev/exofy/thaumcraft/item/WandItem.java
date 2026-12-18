package dev.exofy.thaumcraft.item;

import dev.exofy.thaumcraft.aspect.AspectRegistry;
import dev.exofy.thaumcraft.vis.VisAuraState;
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

import java.util.List;

/** A rechargeable wand storing the six primal vis types independently. */
public final class WandItem extends Item {
    private static final String[] ASPECTS = {"aer", "terra", "ignis", "aqua", "ordo", "perditio"};
    private final int capacity;
    private final int drawRate;

    public WandItem(Settings settings, int capacity, int drawRate) {
        super(settings.maxCount(1));
        this.capacity = capacity;
        this.drawRate = drawRate;
    }

    private static String key(String aspect) {
        return "Vis_" + aspect;
    }

    private int stored(ItemStack stack, String aspect) {
        return Math.max(0, Math.min(capacity, stack.getOrCreateNbt().getInt(key(aspect))));
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!user.isSneaking()) {
            if (world.isClient) return TypedActionResult.success(stack, true);
            user.sendMessage(Text.translatable("message.thaumcraft_reborn.vis.sneak_to_draw")
                    .formatted(Formatting.GRAY), true);
            return TypedActionResult.consume(stack);
        }
        if (!(world instanceof ServerWorld serverWorld)) return TypedActionResult.success(stack, world.isClient);

        VisAuraState aura = VisAuraState.get(serverWorld);
        int total = 0;
        for (String aspect : ASPECTS) {
            int room = capacity - stored(stack, aspect);
            if (room <= 0) continue;
            int amount = aura.extract(serverWorld, user.getChunkPos(),
                    AspectRegistry.id(aspect), Math.min(drawRate, room));
            if (amount > 0) {
                stack.getOrCreateNbt().putInt(key(aspect), stored(stack, aspect) + amount);
                total += amount;
            }
        }
        if (total == 0) {
            user.sendMessage(Text.translatable("message.thaumcraft_reborn.vis.empty_aura")
                    .formatted(Formatting.DARK_GRAY), true);
        } else {
            user.sendMessage(Text.translatable("message.thaumcraft_reborn.vis.drawn", total)
                    .formatted(Formatting.AQUA), true);
        }
        return TypedActionResult.success(stack, false);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        return ActionResult.PASS;
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, net.minecraft.client.item.TooltipContext context) {
        tooltip.add(Text.translatable("tooltip.thaumcraft_reborn.wand.capacity", capacity)
                .formatted(Formatting.GOLD));
        for (String aspect : ASPECTS) {
            tooltip.add(Text.translatable("aspect.thaumcraft_reborn." + aspect)
                    .append(Text.literal(": " + stored(stack, aspect) + " / " + capacity))
                    .formatted(Formatting.GRAY));
        }
        tooltip.add(Text.translatable("tooltip.thaumcraft_reborn.wand.draw")
                .formatted(Formatting.DARK_AQUA));
    }
}

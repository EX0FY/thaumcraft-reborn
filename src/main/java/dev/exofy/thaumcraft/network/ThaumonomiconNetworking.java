package dev.exofy.thaumcraft.network;

import dev.exofy.thaumcraft.aspect.Aspect;
import dev.exofy.thaumcraft.aspect.AspectRegistry;
import dev.exofy.thaumcraft.aspect.AspectCombinationRegistry;
import dev.exofy.thaumcraft.research.ResearchRegistry;
import dev.exofy.thaumcraft.research.ThaumcraftKnowledgeState;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/** Sends the server-authoritative research and aspect journal to the client GUI. */
public final class ThaumonomiconNetworking {
    public static final Identifier OPEN_SCREEN = new Identifier("thaumcraft_reborn", "open_thaumonomicon");

    private ThaumonomiconNetworking() {}

    public static void open(ServerPlayerEntity player, ThaumcraftKnowledgeState knowledge) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(ResearchRegistry.entries().size());
        for (ResearchRegistry.Research research : ResearchRegistry.entries()) {
            buf.writeString(research.id().toString());
            buf.writeString(research.category());
            buf.writeString(research.titleKey());
            buf.writeString(research.descriptionKey());
            buf.writeString(research.parentId());
            buf.writeVarInt(research.gridX());
            buf.writeVarInt(research.gridY());
            buf.writeBoolean(knowledge.hasResearch(player.getUuid(), research.id()));
        }

        buf.writeVarInt(AspectRegistry.all().size());
        for (Aspect aspect : AspectRegistry.all()) {
            buf.writeString(aspect.id().toString());
            buf.writeString(aspect.translationKey());
            buf.writeInt(aspect.color());
            buf.writeBoolean(aspect.primal());
            buf.writeBoolean(knowledge.knows(player.getUuid(), aspect.id()));
            var recipe = AspectCombinationRegistry.all().stream()
                    .filter(combination -> combination.result().equals(aspect.id()))
                    .findFirst().orElse(null);
            buf.writeString(recipe == null ? "" : AspectRegistry.get(recipe.first()).translationKey());
            buf.writeString(recipe == null ? "" : AspectRegistry.get(recipe.second()).translationKey());
        }
        ServerPlayNetworking.send(player, OPEN_SCREEN, buf);
    }
}

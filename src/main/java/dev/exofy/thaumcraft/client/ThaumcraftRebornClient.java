package dev.exofy.thaumcraft.client;

import dev.exofy.thaumcraft.network.ThaumonomiconNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/** Client entrypoint for the Thaumonomicon research journal. */
public final class ThaumcraftRebornClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ThaumonomiconNetworking.OPEN_SCREEN,
                (client, handler, buf, responseSender) -> {
                    List<ThaumonomiconScreen.ResearchEntry> research = readResearch(buf);
                    List<ThaumonomiconScreen.AspectEntry> aspects = readAspects(buf);
                    client.execute(() -> client.setScreen(new ThaumonomiconScreen(research, aspects)));
                });
    }

    private static List<ThaumonomiconScreen.ResearchEntry> readResearch(PacketByteBuf buf) {
        int count = Math.min(buf.readVarInt(), 256);
        List<ThaumonomiconScreen.ResearchEntry> entries = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            entries.add(new ThaumonomiconScreen.ResearchEntry(
                    buf.readString(256), buf.readString(128), buf.readString(256),
                    buf.readString(1024), buf.readString(256), buf.readVarInt(), buf.readVarInt(), buf.readBoolean()));
        }
        return entries;
    }

    private static List<ThaumonomiconScreen.AspectEntry> readAspects(PacketByteBuf buf) {
        int count = Math.min(buf.readVarInt(), 256);
        List<ThaumonomiconScreen.AspectEntry> entries = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            entries.add(new ThaumonomiconScreen.AspectEntry(
                    buf.readString(256), buf.readString(256), buf.readInt(),
                    buf.readBoolean(), buf.readBoolean(), buf.readString(256), buf.readString(256)));
        }
        return entries;
    }
}

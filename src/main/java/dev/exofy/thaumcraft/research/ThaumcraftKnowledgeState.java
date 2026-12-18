package dev.exofy.thaumcraft.research;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.PersistentState;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * World-persistent player scanning knowledge.
 *
 * Knowledge is keyed by player UUID and therefore shared across dimensions
 * belonging to the same save. All mutations are performed on the server.
 */
public final class ThaumcraftKnowledgeState extends PersistentState {
    private static final String STORAGE_KEY = "thaumcraft_reborn_knowledge";
    private static final String PLAYERS_KEY = "Players";
    private static final String UUID_KEY = "UUID";
    private static final String ASPECTS_KEY = "KnownAspects";

    private final Map<UUID, Set<Identifier>> knownAspects = new HashMap<>();

    public static ThaumcraftKnowledgeState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(
                ThaumcraftKnowledgeState::fromNbt,
                ThaumcraftKnowledgeState::new,
                STORAGE_KEY
        );
    }

    public boolean knows(UUID playerId, Identifier aspectId) {
        return knownAspects.getOrDefault(playerId, Collections.emptySet()).contains(aspectId);
    }

    public boolean discover(UUID playerId, Identifier aspectId) {
        boolean added = knownAspects.computeIfAbsent(playerId, ignored -> new HashSet<>()).add(aspectId);
        if (added) {
            markDirty();
        }
        return added;
    }

    public Set<Identifier> knownBy(UUID playerId) {
        return Collections.unmodifiableSet(
                knownAspects.getOrDefault(playerId, Collections.emptySet())
        );
    }

    public static ThaumcraftKnowledgeState fromNbt(NbtCompound nbt) {
        ThaumcraftKnowledgeState state = new ThaumcraftKnowledgeState();
        NbtList players = nbt.getList(PLAYERS_KEY, NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < players.size(); i++) {
            NbtCompound playerTag = players.getCompound(i);
            if (!playerTag.containsUuid(UUID_KEY)) {
                continue;
            }

            UUID playerId = playerTag.getUuid(UUID_KEY);
            NbtList aspects = playerTag.getList(ASPECTS_KEY, NbtElement.STRING_TYPE);
            Set<Identifier> discovered = state.knownAspects.computeIfAbsent(
                    playerId, ignored -> new HashSet<>()
            );
            for (int j = 0; j < aspects.size(); j++) {
                Identifier id = Identifier.tryParse(aspects.getString(j));
                if (id != null) {
                    discovered.add(id);
                }
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList players = new NbtList();
        for (Map.Entry<UUID, Set<Identifier>> entry : knownAspects.entrySet()) {
            NbtCompound playerTag = new NbtCompound();
            playerTag.putUuid(UUID_KEY, entry.getKey());
            NbtList aspects = new NbtList();
            for (Identifier id : entry.getValue()) {
                aspects.add(net.minecraft.nbt.NbtString.of(id.toString()));
            }
            playerTag.put(ASPECTS_KEY, aspects);
            players.add(playerTag);
        }
        nbt.put(PLAYERS_KEY, players);
        return nbt;
    }
}

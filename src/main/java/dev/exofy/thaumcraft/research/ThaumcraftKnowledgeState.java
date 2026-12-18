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
 * World-persistent player research and scanning knowledge.
 * Knowledge is keyed by player UUID and shared across dimensions.
 */
public final class ThaumcraftKnowledgeState extends PersistentState {
    private static final String STORAGE_KEY = "thaumcraft_reborn_knowledge";
    private static final String PLAYERS_KEY = "Players";
    private static final String UUID_KEY = "UUID";
    private static final String ASPECTS_KEY = "KnownAspects";
    private static final String RESEARCH_KEY = "KnownResearch";

    private final Map<UUID, Set<Identifier>> knownAspects = new HashMap<>();
    private final Map<UUID, Set<Identifier>> knownResearch = new HashMap<>();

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
        if (added) markDirty();
        return added;
    }

    public Set<Identifier> knownBy(UUID playerId) {
        return Collections.unmodifiableSet(knownAspects.getOrDefault(playerId, Collections.emptySet()));
    }

    public boolean hasResearch(UUID playerId, Identifier researchId) {
        return knownResearch.getOrDefault(playerId, Collections.emptySet()).contains(researchId);
    }

    public boolean unlockResearch(UUID playerId, Identifier researchId) {
        boolean added = knownResearch.computeIfAbsent(playerId, ignored -> new HashSet<>()).add(researchId);
        if (added) markDirty();
        return added;
    }

    public Set<Identifier> researchBy(UUID playerId) {
        return Collections.unmodifiableSet(knownResearch.getOrDefault(playerId, Collections.emptySet()));
    }

    public static ThaumcraftKnowledgeState fromNbt(NbtCompound nbt) {
        ThaumcraftKnowledgeState state = new ThaumcraftKnowledgeState();
        NbtList players = nbt.getList(PLAYERS_KEY, NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < players.size(); i++) {
            NbtCompound playerTag = players.getCompound(i);
            if (!playerTag.containsUuid(UUID_KEY)) continue;

            UUID playerId = playerTag.getUuid(UUID_KEY);
            readIdentifiers(playerTag, ASPECTS_KEY, state.knownAspects, playerId);
            readIdentifiers(playerTag, RESEARCH_KEY, state.knownResearch, playerId);
        }
        return state;
    }

    private static void readIdentifiers(NbtCompound playerTag, String key,
                                        Map<UUID, Set<Identifier>> target, UUID playerId) {
        NbtList values = playerTag.getList(key, NbtElement.STRING_TYPE);
        Set<Identifier> ids = target.computeIfAbsent(playerId, ignored -> new HashSet<>());
        for (int i = 0; i < values.size(); i++) {
            Identifier id = Identifier.tryParse(values.getString(i));
            if (id != null) ids.add(id);
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList players = new NbtList();
        Set<UUID> playerIds = new HashSet<>(knownAspects.keySet());
        playerIds.addAll(knownResearch.keySet());

        for (UUID playerId : playerIds) {
            NbtCompound playerTag = new NbtCompound();
            playerTag.putUuid(UUID_KEY, playerId);
            writeIdentifiers(playerTag, ASPECTS_KEY, knownAspects.getOrDefault(playerId, Collections.emptySet()));
            writeIdentifiers(playerTag, RESEARCH_KEY, knownResearch.getOrDefault(playerId, Collections.emptySet()));
            players.add(playerTag);
        }
        nbt.put(PLAYERS_KEY, players);
        return nbt;
    }

    private static void writeIdentifiers(NbtCompound tag, String key, Set<Identifier> ids) {
        NbtList values = new NbtList();
        for (Identifier id : ids) values.add(net.minecraft.nbt.NbtString.of(id.toString()));
        tag.put(key, values);
    }
}
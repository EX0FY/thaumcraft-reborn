package dev.exofy.thaumcraft.vis;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;

/**
 * Persistent ambient aura for each visited chunk. Aura slowly regenerates
 * and is shared by players, while stored wand vis remains in the ItemStack.
 */
public final class VisAuraState extends PersistentState {
    private static final String STORAGE_KEY = "thaumcraft_reborn_vis_aura";
    private static final String ENTRIES_KEY = "Chunks";
    private static final String POS_KEY = "Pos";
    private static final String VALUES_KEY = "Values";
    private static final String TICK_KEY = "Tick";
    private static final String[] PRIMAL = {"aer", "terra", "ignis", "aqua", "ordo", "perditio"};
    private static final int AURA_CAP = 100;
    private static final long REGEN_INTERVAL = 1200L;

    private static final class ChunkAura {
        private final int[] values = new int[6];
        private long lastTick;
    }

    private final Map<Long, ChunkAura> chunks = new HashMap<>();

    public static VisAuraState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(
                VisAuraState::fromNbt, VisAuraState::new, STORAGE_KEY);
    }

    public int extract(ServerWorld world, ChunkPos pos, Identifier aspectId, int requested) {
        int index = primalIndex(aspectId);
        if (index < 0 || requested <= 0) return 0;
        ChunkAura aura = chunks.computeIfAbsent(pos.toLong(), key -> createAura(pos, world.getTime()));
        regenerate(aura, world.getTime());
        int extracted = Math.min(requested, aura.values[index]);
        if (extracted > 0) {
            aura.values[index] -= extracted;
            markDirty();
        }
        return extracted;
    }

    private static int primalIndex(Identifier id) {
        if (id == null || !id.getNamespace().equals("thaumcraft_reborn")) return -1;
        for (int i = 0; i < PRIMAL.length; i++) if (PRIMAL[i].equals(id.getPath())) return i;
        return -1;
    }

    private static ChunkAura createAura(ChunkPos pos, long tick) {
        ChunkAura aura = new ChunkAura();
        long seed = pos.toLong() ^ 0x9E3779B97F4A7C15L;
        for (int i = 0; i < 6; i++) {
            seed = mix(seed + i * 0x632BE59BD9B4E019L);
            aura.values[i] = 35 + (int) Math.floorMod(seed, 46);
        }
        aura.lastTick = tick;
        return aura;
    }

    private static long mix(long value) {
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }

    private static void regenerate(ChunkAura aura, long tick) {
        long elapsed = Math.max(0L, tick - aura.lastTick);
        long units = elapsed / REGEN_INTERVAL;
        if (units <= 0) return;
        for (int i = 0; i < aura.values.length; i++) {
            aura.values[i] = Math.min(AURA_CAP, aura.values[i] + (int) Math.min(units, AURA_CAP));
        }
        aura.lastTick += units * REGEN_INTERVAL;
    }

    public static VisAuraState fromNbt(NbtCompound nbt) {
        VisAuraState state = new VisAuraState();
        NbtList entries = nbt.getList(ENTRIES_KEY, NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < entries.size(); i++) {
            NbtCompound entry = entries.getCompound(i);
            ChunkAura aura = new ChunkAura();
            aura.lastTick = entry.getLong(TICK_KEY);
            NbtList values = entry.getList(VALUES_KEY, NbtElement.INT_TYPE);
            for (int j = 0; j < Math.min(6, values.size()); j++) {
                aura.values[j] = Math.max(0, Math.min(AURA_CAP, values.getInt(j)));
            }
            state.chunks.put(entry.getLong(POS_KEY), aura);
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList entries = new NbtList();
        for (Map.Entry<Long, ChunkAura> stored : chunks.entrySet()) {
            NbtCompound entry = new NbtCompound();
            entry.putLong(POS_KEY, stored.getKey());
            entry.putLong(TICK_KEY, stored.getValue().lastTick);
            NbtList values = new NbtList();
            for (int value : stored.getValue().values) values.add(net.minecraft.nbt.NbtInt.of(value));
            entry.put(VALUES_KEY, values);
            entries.add(entry);
        }
        nbt.put(ENTRIES_KEY, entries);
        return nbt;
    }
}

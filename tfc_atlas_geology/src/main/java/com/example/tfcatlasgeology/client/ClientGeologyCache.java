package com.example.tfcatlasgeology.client;

import com.example.tfcatlasgeology.geology.ChunkGeology;
import net.minecraft.world.level.ChunkPos;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ClientGeologyCache {
    private static final Map<Long, ChunkGeology> CACHE = new ConcurrentHashMap<>();

    private ClientGeologyCache() {}

    public static void putAll(Collection<ChunkGeology> entries) {
        for (ChunkGeology g : entries) {
            CACHE.put(ChunkPos.asLong(g.chunkX(), g.chunkZ()), g);
        }
    }

    public static ChunkGeology get(int chunkX, int chunkZ) {
        return CACHE.get(ChunkPos.asLong(chunkX, chunkZ));
    }

    public static void clear() {
        CACHE.clear();
    }
}

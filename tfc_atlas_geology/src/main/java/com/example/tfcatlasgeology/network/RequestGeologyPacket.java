package com.example.tfcatlasgeology.network;

import com.example.tfcatlasgeology.geology.ChunkGeology;
import com.example.tfcatlasgeology.geology.GeologySampler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class RequestGeologyPacket {
    private final int centerChunkX;
    private final int centerChunkZ;
    private final int radiusChunks;

    public RequestGeologyPacket(int centerChunkX, int centerChunkZ, int radiusChunks) {
        this.centerChunkX = centerChunkX;
        this.centerChunkZ = centerChunkZ;
        this.radiusChunks = radiusChunks;
    }

    public static void encode(RequestGeologyPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.centerChunkX);
        buf.writeInt(msg.centerChunkZ);
        buf.writeInt(msg.radiusChunks);
    }

    public static RequestGeologyPacket decode(FriendlyByteBuf buf) {
        return new RequestGeologyPacket(buf.readInt(), buf.readInt(), buf.readInt());
    }

    public static void handle(RequestGeologyPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;

            int radius = Math.min(Math.max(msg.radiusChunks, 1), 16);
            List<ChunkGeology> results = new ArrayList<>();

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    ChunkPos pos = new ChunkPos(msg.centerChunkX + dx, msg.centerChunkZ + dz);
                    if (player.serverLevel().hasChunk(pos.x, pos.z)) {
                        results.add(GeologySampler.sample(player.serverLevel(), pos));
                    }
                }
            }

            if (!results.isEmpty()) {
                ModNetwork.sendToPlayer(player, new SyncGeologyPacket(results));
            }
        });
        ctx.setPacketHandled(true);
    }
}

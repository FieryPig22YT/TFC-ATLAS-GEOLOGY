package com.example.tfcatlasgeology.network;

import com.example.tfcatlasgeology.client.ClientGeologyCache;
import com.example.tfcatlasgeology.geology.ChunkGeology;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class SyncGeologyPacket {
    private final List<ChunkGeology> chunks;

    public SyncGeologyPacket(List<ChunkGeology> chunks) {
        this.chunks = chunks;
    }

    public static void encode(SyncGeologyPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.chunks.size());
        for (ChunkGeology g : msg.chunks) {
            g.writeToBuf(buf);
        }
    }

    public static SyncGeologyPacket decode(FriendlyByteBuf buf) {
        int size = buf.readInt();
        List<ChunkGeology> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(ChunkGeology.readFromBuf(buf));
        }
        return new SyncGeologyPacket(list);
    }

    public static void handle(SyncGeologyPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientGeologyCache.putAll(msg.chunks))
        );
        ctx.setPacketHandled(true);
    }
}

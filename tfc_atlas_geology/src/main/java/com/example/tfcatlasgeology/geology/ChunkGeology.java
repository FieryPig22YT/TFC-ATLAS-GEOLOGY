package com.example.tfcatlasgeology.geology;

import net.minecraft.network.FriendlyByteBuf;

public record ChunkGeology(
    int chunkX,
    int chunkZ,
    String topRockId,
    String middleRockId,
    String bottomRockId,
    float avgTempC,
    float rainfallMm
) {
    public void writeToBuf(FriendlyByteBuf buf) {
        buf.writeInt(chunkX);
        buf.writeInt(chunkZ);
        buf.writeUtf(topRockId);
        buf.writeUtf(middleRockId);
        buf.writeUtf(bottomRockId);
        buf.writeFloat(avgTempC);
        buf.writeFloat(rainfallMm);
    }

    public static ChunkGeology readFromBuf(FriendlyByteBuf buf) {
        return new ChunkGeology(
            buf.readInt(),
            buf.readInt(),
            buf.readUtf(),
            buf.readUtf(),
            buf.readUtf(),
            buf.readFloat(),
            buf.readFloat()
        );
    }
}

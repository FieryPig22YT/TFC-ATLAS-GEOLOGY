package com.example.tfcatlasgeology.network;

import com.example.tfcatlasgeology.TfcAtlasGeologyMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(TfcAtlasGeologyMod.MOD_ID, "main"),
        () -> PROTOCOL_VERSION,
        PROTOCOL_VERSION::equals,
        PROTOCOL_VERSION::equals
    );

    private ModNetwork() {}

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(
            id++,
            RequestGeologyPacket.class,
            RequestGeologyPacket::encode,
            RequestGeologyPacket::decode,
            RequestGeologyPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
        CHANNEL.registerMessage(
            id++,
            SyncGeologyPacket.class,
            SyncGeologyPacket::encode,
            SyncGeologyPacket::decode,
            SyncGeologyPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
    }

    public static void sendToServer(Object packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void sendToPlayer(ServerPlayer player, Object packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
}

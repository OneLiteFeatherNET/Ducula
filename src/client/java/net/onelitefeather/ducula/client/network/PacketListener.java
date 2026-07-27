package net.onelitefeather.ducula.client.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.onelitefeather.ducula.client.DuculaModClient;
import net.onelitefeather.ducula.client.network.packet.ClientboundHandshakePayload;
import net.onelitefeather.ducula.client.network.packet.ServerboundHandshakePayload;
import net.onelitefeather.ducula.client.service.RegionStoreService;
import org.apache.commons.lang3.NotImplementedException;

import java.util.UUID;

public record PacketListener(RegionStoreService regionStore) {

    public void registerGlobalReceiver() {
        PayloadTypeRegistry.serverboundPlay().register(ClientboundHandshakePayload.PAYLOAD_TYPE, ClientboundHandshakePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ServerboundHandshakePayload.PAYLOAD_TYPE, ServerboundHandshakePayload.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(ServerboundHandshakePayload.PAYLOAD_TYPE, (payload, context) -> {
            Minecraft.getInstance().execute(() -> {
                var player = context.player();
                var status = payload.status();
                switch (status) {
                    case 0x00 -> handleHelloAck(payload, player);
                    case 0x01 -> handleInvalidVersion(payload, player);
                    case 0x02 -> handleHandshakeRejected(payload, player);
                    case 0x10 -> this.regionStore.addAndBuild(null);
                    case 0x11 -> this.regionStore.remove(UUID.randomUUID());
                    case 0x12 -> this.regionStore.updateMetadata(null);
                    case 0x13 -> this.regionStore.clear(null);
                    case 0x14 -> this.regionStore.readBatch(null);
                    default ->
                            throw new NotImplementedException("No implementation for status %s found!".formatted(status));
                }
            });
        });

        handleServerLogin();
    }

    private void handleInvalidVersion(ServerboundHandshakePayload handshake, LocalPlayer player) {
        player.sendSystemMessage(Component.literal("Outdated protocol version! I'm running on %s".formatted(handshake.serverProtocolVersion())));
    }

    private void handleHandshakeRejected(ServerboundHandshakePayload handshake, LocalPlayer player) {
        if (isHandshakeAccepted(handshake)) return;
        player.sendSystemMessage(Component.literal("The handshake got rejected by the Server!").withColor(TextColor.RED));
    }

    private void handleHelloAck(ServerboundHandshakePayload handshake, LocalPlayer player) {
        if (!isHandshakeAccepted(handshake)) return;
        player.sendSystemMessage(Component.literal("The handshake with the Server was successful").withColor(TextColor.GREEN));
    }

    private void sendHandshakeToServer(byte packetType, int protocolVersion, String modVersion, byte capabilities) {
        ClientPlayNetworking.send(new ClientboundHandshakePayload(packetType, protocolVersion, modVersion, capabilities));
    }

    public void handleServerLogin() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            sendHandshakeToServer((byte) 0x00, 1, DuculaModClient.getVersion(), (byte) 0x01);
        });
    }

    private boolean isHandshakeAccepted(ServerboundHandshakePayload handshake) {
        return handshake.accepted();
    }

}

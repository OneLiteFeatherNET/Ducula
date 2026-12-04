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
import net.onelitefeather.ducula.client.network.packet.RegionAddPayload;
import net.onelitefeather.ducula.client.network.packet.RegionBatchPayload;
import net.onelitefeather.ducula.client.network.packet.RegionClearPayload;
import net.onelitefeather.ducula.client.network.packet.RegionRemovePayload;
import net.onelitefeather.ducula.client.network.packet.RegionSelectPayload;
import net.onelitefeather.ducula.client.network.packet.ServerboundHandshakePayload;
import net.onelitefeather.ducula.client.service.RegionStoreService;

public record PacketListener(RegionStoreService regionStore) {

    public void registerGlobalReceiver() {
        // Register payload codecs
        PayloadTypeRegistry.serverboundPlay().register(ClientboundHandshakePayload.PAYLOAD_TYPE, ClientboundHandshakePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RegionSelectPayload.PAYLOAD_TYPE, RegionSelectPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ServerboundHandshakePayload.PAYLOAD_TYPE, ServerboundHandshakePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(RegionAddPayload.PAYLOAD_TYPE, RegionAddPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(RegionRemovePayload.PAYLOAD_TYPE, RegionRemovePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(RegionClearPayload.PAYLOAD_TYPE, RegionClearPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(RegionBatchPayload.PAYLOAD_TYPE, RegionBatchPayload.CODEC);

        // Register handlers
        ClientPlayNetworking.registerGlobalReceiver(ServerboundHandshakePayload.PAYLOAD_TYPE, (payload, context) -> {
            Minecraft.getInstance().execute(() -> {
                var player = context.player();
                var status = payload.status();
                switch (status) {
                    case 0x00 -> handleHelloAck(payload, player);
                    case 0x01 -> handleInvalidVersion(payload, player);
                    case 0x02 -> handleHandshakeRejected(payload, player);
                    default -> DuculaModClient.LOGGER.warn("Unknown handshake status: {}", status);
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(RegionAddPayload.PAYLOAD_TYPE, (payload, context) -> {
            DuculaModClient.LOGGER.debug("Received RegionAddPayload: regionId={}, shapeType={}, pointsCount={}",
                    payload.regionId(), payload.shapeType(), payload.pointCount());
            Minecraft.getInstance().execute(() -> this.regionStore.addAndBuild(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(RegionRemovePayload.PAYLOAD_TYPE, (payload, context) -> {
            DuculaModClient.LOGGER.debug("Received RegionRemovePayload: regionId={}", payload.regionId());
            Minecraft.getInstance().execute(() -> this.regionStore.remove(payload.regionId()));
        });

        ClientPlayNetworking.registerGlobalReceiver(RegionClearPayload.PAYLOAD_TYPE, (payload, context) -> {
            DuculaModClient.LOGGER.debug("Received RegionClearPayload: scope={}, dimension={}", payload.scope(), payload.dimension());
            Minecraft.getInstance().execute(this.regionStore::clear);
        });

        ClientPlayNetworking.registerGlobalReceiver(RegionBatchPayload.PAYLOAD_TYPE, (payload, context) -> {
            DuculaModClient.LOGGER.debug("Received RegionBatchPayload with {} regions",
                    payload.regions() != null ? payload.regions().size() : 0);
            Minecraft.getInstance().execute(() -> {
                if (payload.regions() != null) {
                    this.regionStore.readBatch(payload.regions());
                }
            });
        });

        handleServerLogin();
        handleServerDisconnect();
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

    public void handleServerDisconnect() {
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            this.regionStore.clear();
        });
    }

    private boolean isHandshakeAccepted(ServerboundHandshakePayload handshake) {
        return handshake.accepted();
    }
}

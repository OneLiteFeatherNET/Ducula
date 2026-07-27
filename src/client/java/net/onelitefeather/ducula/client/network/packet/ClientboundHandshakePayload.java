package net.onelitefeather.ducula.client.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ClientboundHandshakePayload(byte packetType, int protocolVersion, String modVersion, byte capabilities)
        implements CustomPacketPayload {

    private static final Identifier CHANNEL = Identifier.fromNamespaceAndPath("ducula", "handshake");

    public static final CustomPacketPayload.Type<ClientboundHandshakePayload> PAYLOAD_TYPE = new CustomPacketPayload.Type<>(CHANNEL);

    public static final StreamCodec<FriendlyByteBuf, ClientboundHandshakePayload> CODEC =
            CustomPacketPayload.codec(ClientboundHandshakePayload::write, ClientboundHandshakePayload::new);

    private ClientboundHandshakePayload(final FriendlyByteBuf input) {
        this(input.readByte(), input.readVarInt(), input.readUtf(), input.readByte());
    }

    private void write(final FriendlyByteBuf output) {
        output.writeByte(this.packetType());
        output.writeVarInt(this.protocolVersion());
        output.writeUtf(this.modVersion());
        output.writeByte(this.capabilities());
    }

    @Override
    public Type<ClientboundHandshakePayload> type() {
        return PAYLOAD_TYPE;
    }
}

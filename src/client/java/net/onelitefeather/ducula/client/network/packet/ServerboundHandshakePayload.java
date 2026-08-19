package net.onelitefeather.ducula.client.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ServerboundHandshakePayload(
        byte packetType,
        byte status,
        int serverProtocolVersion,
        String message
) implements CustomPacketPayload {

    private static final Identifier CHANNEL = Identifier.fromNamespaceAndPath("ducula", "helloack");

    public static final StreamCodec<FriendlyByteBuf, ServerboundHandshakePayload> CODEC =
            CustomPacketPayload.codec(ServerboundHandshakePayload::write, ServerboundHandshakePayload::new);

    public static final CustomPacketPayload.Type<ServerboundHandshakePayload> PAYLOAD_TYPE =
            new CustomPacketPayload.Type<>(CHANNEL);

    private ServerboundHandshakePayload(final FriendlyByteBuf input) {
        this(input.readByte(), input.readByte(), input.readVarInt(), input.readUtf());
    }

    private void write(final FriendlyByteBuf output) {
        output.writeByte(this.packetType());
        output.writeByte(this.status());
        output.writeVarInt(this.serverProtocolVersion());
        output.writeUtf(this.message());
    }

    @Override
    public Type<ServerboundHandshakePayload> type() {
        return PAYLOAD_TYPE;
    }

    public boolean accepted() {
        return this.status() == 0x00;
    }
}

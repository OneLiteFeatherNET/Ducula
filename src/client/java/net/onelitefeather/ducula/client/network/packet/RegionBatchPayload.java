package net.onelitefeather.ducula.client.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RegionBatchPayload(byte packetType, int regionCount) implements CustomPacketPayload {

    //TODO: Add regions

    private static final Identifier CHANNEL = Identifier.fromNamespaceAndPath("ducula", "region_batch");

    public static final CustomPacketPayload.Type<ServerboundHandshakePayload> PAYLOAD_TYPE = new CustomPacketPayload.Type<>(CHANNEL);

    public static final StreamCodec<FriendlyByteBuf, RegionBatchPayload> CODEC =
            CustomPacketPayload.codec(RegionBatchPayload::write, RegionBatchPayload::new);

    private RegionBatchPayload(final FriendlyByteBuf input) {
        this(input.readByte(), input.readVarInt());
    }

    private void write(final FriendlyByteBuf output) {
        output.writeByte(this.packetType());
        output.writeVarInt(this.regionCount());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PAYLOAD_TYPE;
    }
}

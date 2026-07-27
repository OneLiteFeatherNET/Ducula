package net.onelitefeather.ducula.client.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public record RegionRemovePayload(byte packetType, UUID regionId) implements CustomPacketPayload {

    private static final Identifier CHANNEL = Identifier.fromNamespaceAndPath("ducula", "region_remove");

    public static final CustomPacketPayload.Type<ServerboundHandshakePayload> PAYLOAD_TYPE =
            new CustomPacketPayload.Type<>(CHANNEL);

    public static final StreamCodec<FriendlyByteBuf, RegionRemovePayload> CODEC =
            CustomPacketPayload.codec(RegionRemovePayload::write, RegionRemovePayload::new);

    private RegionRemovePayload(final FriendlyByteBuf input) {
        this(input.readByte(), input.readUUID());
    }

    private void write(final FriendlyByteBuf output) {
        output.writeByte(this.packetType());
        output.writeUUID(this.regionId());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PAYLOAD_TYPE;
    }
}

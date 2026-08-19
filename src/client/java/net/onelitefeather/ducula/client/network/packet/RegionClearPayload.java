package net.onelitefeather.ducula.client.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RegionClearPayload(byte packetType, byte scope, String dimension) implements CustomPacketPayload {

    private static final Identifier CHANNEL = Identifier.fromNamespaceAndPath("ducula", "region_clear");

    public static final CustomPacketPayload.Type<RegionClearPayload> PAYLOAD_TYPE =
            new CustomPacketPayload.Type<>(CHANNEL);

    public static final StreamCodec<FriendlyByteBuf, RegionClearPayload> CODEC =
            CustomPacketPayload.codec(RegionClearPayload::write, RegionClearPayload::new);

    private RegionClearPayload(final FriendlyByteBuf input) {
        this(input.readByte(), input.readByte(), input.readUtf());
    }

    private void write(final FriendlyByteBuf output) {
        output.writeByte(this.packetType());
        output.writeByte(this.scope());
        output.writeUtf(this.dimension() != null ? this.dimension() : "");
    }

    @Override
    public Type<RegionClearPayload> type() {
        return PAYLOAD_TYPE;
    }
}
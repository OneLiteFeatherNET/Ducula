package net.onelitefeather.ducula.client.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public record RegionBatchPayload(byte packetType, int regionCount, List<RegionAddPayload> regions) implements CustomPacketPayload {

    private static final Identifier CHANNEL = Identifier.fromNamespaceAndPath("ducula", "region_batch");
    // The entries of a batch are sent without a packet type, they are regular region adds
    private static final byte REGION_ADD = 0x10;

    public static final CustomPacketPayload.Type<RegionBatchPayload> PAYLOAD_TYPE = new CustomPacketPayload.Type<>(CHANNEL);

    public static final StreamCodec<FriendlyByteBuf, RegionBatchPayload> CODEC =
            CustomPacketPayload.codec(RegionBatchPayload::write, RegionBatchPayload::new);

    private RegionBatchPayload(final FriendlyByteBuf input) {
        this(input.readByte(), readRegions(input));
    }

    public RegionBatchPayload(byte packetType, List<RegionAddPayload> regions) {
        this(packetType, regions.size(), regions);
    }

    private static List<RegionAddPayload> readRegions(FriendlyByteBuf input) {
        int count = RegionAddPayload.readCount(input, RegionAddPayload.MIN_BODY_SIZE, "regions");
        List<RegionAddPayload> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            list.add(RegionAddPayload.readBody(input, REGION_ADD));
        }
        return list;
    }

    private void write(final FriendlyByteBuf output) {
        output.writeByte(this.packetType());
        output.writeVarInt(this.regions() != null ? this.regions().size() : this.regionCount());
        if (this.regions() != null) {
            for (RegionAddPayload region : this.regions()) {
                region.writeBody(output);
            }
        }
    }

    @Override
    public Type<RegionBatchPayload> type() {
        return PAYLOAD_TYPE;
    }
}

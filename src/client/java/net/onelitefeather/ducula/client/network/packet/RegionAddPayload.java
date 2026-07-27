package net.onelitefeather.ducula.client.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public record RegionAddPayload(byte packetType,
                               UUID regionId,
                               byte hasParent,
                               UUID parentId,
                               byte shapeType,
                               byte flags,
                               int color,
                               int pointCount,
                               float[] points,
                               int metaLength,
                               byte metadata) implements CustomPacketPayload  {

    private static final Identifier CHANNEL = Identifier.fromNamespaceAndPath("ducula", "region_add");

    public static final CustomPacketPayload.Type<RegionAddPayload> PAYLOAD_TYPE = new CustomPacketPayload.Type<>(CHANNEL);

    public static final StreamCodec<FriendlyByteBuf, RegionAddPayload> CODEC =
            CustomPacketPayload.codec(RegionAddPayload::write, RegionAddPayload::new);

    private RegionAddPayload(final FriendlyByteBuf input) {
        this(input.readByte(), // packetType
                input.readUUID(), // regionId
                input.readByte(), // has parent
                input.readUUID(), // parent id
                input.readByte(), // shape type
                input.readByte(), // flags
                input.readInt(),  // color
                input.readVarInt(), // point count
                null, // points
                input.readVarInt(), // meta data length
                input.readByte()); // metadata
    }

    private void write(final FriendlyByteBuf output) {
        output.writeByte(this.packetType());
        output.writeUUID(this.regionId());
        output.writeByte(this.hasParent());
        output.writeUUID(this.parentId());
        output.writeByte(this.shapeType());
        output.writeByte(this.flags());
        output.writeInt(this.color());
        output.writeInt(this.pointCount());

        //TODO: Add points

        output.writeVarInt(this.metaLength());
        output.writeByte(this.metadata());

    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PAYLOAD_TYPE;
    }
}

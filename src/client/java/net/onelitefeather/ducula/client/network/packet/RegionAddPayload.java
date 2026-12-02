package net.onelitefeather.ducula.client.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public record RegionAddPayload(
        byte packetType,
        UUID regionId,
        @Nullable UUID parentId,
        byte shapeType,
        byte flags,
        int color,
        int pointCount,
        double[] points,
        byte[] metadata
) implements CustomPacketPayload {

    private static final Identifier CHANNEL = Identifier.fromNamespaceAndPath("ducula", "region_add");

    public static final CustomPacketPayload.Type<RegionAddPayload> PAYLOAD_TYPE = new CustomPacketPayload.Type<>(CHANNEL);

    public static final StreamCodec<FriendlyByteBuf, RegionAddPayload> CODEC =
            CustomPacketPayload.codec(RegionAddPayload::write, RegionAddPayload::read);

    public RegionAddPayload(final FriendlyByteBuf input) {
        this(read(input));
    }

    private RegionAddPayload(RegionAddPayload copy) {
        this(
                copy.packetType(),
                copy.regionId(),
                copy.parentId(),
                copy.shapeType(),
                copy.flags(),
                copy.color(),
                copy.pointCount(),
                copy.points(),
                copy.metadata()
        );
    }

    public static RegionAddPayload read(final FriendlyByteBuf input) {
        return readBody(input, input.readByte());
    }

    /**
     * Reads a region without its packet type, like the entries of a {@link RegionBatchPayload}.
     *
     * @param input      the buffer to read from
     * @param packetType the packet type to store in the payload
     * @return the read payload
     */
    public static RegionAddPayload readBody(final FriendlyByteBuf input, byte packetType) {
        UUID regionId = input.readUUID();
        boolean hasParent = input.readBoolean();
        UUID parentId = hasParent ? input.readUUID() : null;
        byte shapeType = input.readByte();
        byte flags = input.readByte();
        int color = input.readInt();
        int pointCount = input.readVarInt();

        double[] points = new double[pointCount * 3];
        for (int i = 0; i < points.length; i++) {
            points[i] = input.readFloat();
        }

        byte[] metadata = input.readByteArray();

        return new RegionAddPayload(packetType, regionId, parentId, shapeType, flags, color, pointCount, points, metadata);
    }

    public void write(final FriendlyByteBuf output) {
        output.writeByte(this.packetType());
        writeBody(output);
    }

    /**
     * Writes the region without its packet type, like the entries of a {@link RegionBatchPayload}.
     *
     * @param output the buffer to write to
     */
    public void writeBody(final FriendlyByteBuf output) {
        output.writeUUID(this.regionId());
        if (this.parentId() != null) {
            output.writeBoolean(true);
            output.writeUUID(this.parentId());
        } else {
            output.writeBoolean(false);
        }
        output.writeByte(this.shapeType());
        output.writeByte(this.flags());
        output.writeInt(this.color());
        output.writeVarInt(this.pointCount());
        if (this.points() != null) {
            for (double point : this.points()) {
                output.writeFloat((float) point);
            }
        }
        if (this.metadata() != null) {
            output.writeByteArray(this.metadata());
        } else {
            output.writeByteArray(new byte[0]);
        }
    }

    @Override
    public Type<RegionAddPayload> type() {
        return PAYLOAD_TYPE;
    }
}

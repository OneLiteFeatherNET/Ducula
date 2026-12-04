package net.onelitefeather.ducula.client.network.packet;

import io.netty.handler.codec.DecoderException;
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

    // A point is three floats
    private static final int POINT_SIZE = 3 * Float.BYTES;

    // The smallest region body: id, parent marker, shape type, flags, color, point count and metadata length
    static final int MIN_BODY_SIZE = 16 + 1 + 1 + 1 + Integer.BYTES + 1 + 1;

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
        int pointCount = readCount(input, POINT_SIZE, "points");

        double[] points = new double[pointCount * 3];
        for (int i = 0; i < points.length; i++) {
            points[i] = input.readFloat();
        }

        byte[] metadata = input.readByteArray();

        return new RegionAddPayload(packetType, regionId, parentId, shapeType, flags, color, pointCount, points, metadata);
    }

    /**
     * Reads a count and checks that the rest of the packet can hold that many entries,
     * so a broken or hostile packet can not make the client allocate huge arrays.
     *
     * @param input     the buffer to read from
     * @param entrySize the smallest size of one entry in bytes
     * @param name      the name of the entries for the error message
     * @return the read count
     * @throws DecoderException if the count is negative or larger than the rest of the packet
     */
    static int readCount(final FriendlyByteBuf input, int entrySize, String name) {
        int count = input.readVarInt();
        if (count < 0 || count > input.readableBytes() / entrySize) {
            throw new DecoderException("Invalid number of " + name + ": " + count);
        }
        return count;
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

package net.onelitefeather.ducula.client.network;

import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.onelitefeather.ducula.client.network.packet.RegionAddPayload;
import net.onelitefeather.ducula.client.network.packet.RegionBatchPayload;
import net.onelitefeather.ducula.client.network.packet.RegionClearPayload;
import net.onelitefeather.ducula.client.network.packet.RegionRemovePayload;
import net.onelitefeather.ducula.client.network.packet.ServerboundHandshakePayload;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RegionPayloadTest {

    @Test
    void testRegionAddPayloadCodec() {
        UUID regionId = UUID.randomUUID();
        UUID parentId = UUID.randomUUID();
        double[] points = {1.5, 2.5, 3.5, 4.5, 5.5, 6.5};
        byte[] metadata = {0x01, 0x02, 0x03};

        RegionAddPayload original = new RegionAddPayload(
                (byte) 0x10,
                regionId,
                parentId,
                (byte) 0x02, // Polygon
                (byte) 0x04,
                0xAABBCCDD,
                2,
                points,
                metadata
        );

        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        StreamCodec<FriendlyByteBuf, RegionAddPayload> codec = RegionAddPayload.CODEC;
        codec.encode(buf, original);

        RegionAddPayload decoded = codec.decode(buf);

        assertEquals(original.packetType(), decoded.packetType());
        assertEquals(original.regionId(), decoded.regionId());
        assertEquals(original.parentId(), decoded.parentId());
        assertEquals(original.shapeType(), decoded.shapeType());
        assertEquals(original.flags(), decoded.flags());
        assertEquals(original.color(), decoded.color());
        assertEquals(original.pointCount(), decoded.pointCount());
        assertArrayEquals(original.points(), decoded.points());
        assertArrayEquals(original.metadata(), decoded.metadata());
    }

    @Test
    void testRegionRemovePayloadCodec() {
        UUID regionId = UUID.randomUUID();
        RegionRemovePayload original = new RegionRemovePayload((byte) 0x11, regionId);

        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        RegionRemovePayload.CODEC.encode(buf, original);
        RegionRemovePayload decoded = RegionRemovePayload.CODEC.decode(buf);

        assertEquals(original.packetType(), decoded.packetType());
        assertEquals(original.regionId(), decoded.regionId());
    }

    @Test
    void testRegionClearPayloadCodec() {
        RegionClearPayload original = new RegionClearPayload((byte) 0x13, (byte) 0x01, "minecraft:overworld");

        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        RegionClearPayload.CODEC.encode(buf, original);
        RegionClearPayload decoded = RegionClearPayload.CODEC.decode(buf);

        assertEquals(original.packetType(), decoded.packetType());
        assertEquals(original.scope(), decoded.scope());
        assertEquals(original.dimension(), decoded.dimension());
    }

    @Test
    void testRegionBatchPayloadCodec() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        RegionAddPayload p1 = new RegionAddPayload((byte) 0x10, id1, null, (byte) 0x05, (byte) 0, 0x112233, 1, new double[]{1, 2, 3}, new byte[0]);
        RegionAddPayload p2 = new RegionAddPayload((byte) 0x10, id2, null, (byte) 0x05, (byte) 0, 0x445566, 1, new double[]{4, 5, 6}, new byte[0]);

        RegionBatchPayload original = new RegionBatchPayload((byte) 0x14, List.of(p1, p2));

        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        RegionBatchPayload.CODEC.encode(buf, original);
        RegionBatchPayload decoded = RegionBatchPayload.CODEC.decode(buf);

        assertEquals(original.packetType(), decoded.packetType());
        assertEquals(2, decoded.regions().size());
        assertEquals(id1, decoded.regions().get(0).regionId());
        assertEquals(id2, decoded.regions().get(1).regionId());
    }

    @Test
    void testRegionBatchPayloadReadsEntriesWithoutPacketType() {
        UUID id = UUID.randomUUID();
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        // Written like the server does it: the entries of a batch have no packet type of their own
        buf.writeByte(0x14);
        buf.writeVarInt(1);
        buf.writeUUID(id);
        buf.writeBoolean(false);
        buf.writeByte(0x01);
        buf.writeByte(0x04);
        buf.writeInt(0xFF33CC33);
        buf.writeVarInt(2);
        for (float value : new float[]{1, 64, 2, 3, 65, 4}) {
            buf.writeFloat(value);
        }
        buf.writeByteArray("Kitchen".getBytes());

        RegionBatchPayload decoded = RegionBatchPayload.CODEC.decode(buf);

        assertEquals(1, decoded.regions().size());
        RegionAddPayload region = decoded.regions().getFirst();
        assertEquals(id, region.regionId());
        assertEquals((byte) 0x01, region.shapeType());
        assertEquals(0xFF33CC33, region.color());
        assertArrayEquals(new double[]{1, 64, 2, 3, 65, 4}, region.points());
        assertEquals("Kitchen", new String(region.metadata()));
        assertEquals(0, buf.readableBytes());
    }

    @Test
    void testRegionAddPayloadRejectsPointCountLargerThanThePacket() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeByte(0x10);
        writeRegionHeader(buf);
        buf.writeVarInt(Integer.MAX_VALUE);

        assertThrows(DecoderException.class, () -> RegionAddPayload.CODEC.decode(buf));
    }

    @Test
    void testRegionAddPayloadRejectsNegativePointCount() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeByte(0x10);
        writeRegionHeader(buf);
        buf.writeVarInt(-1);

        assertThrows(DecoderException.class, () -> RegionAddPayload.CODEC.decode(buf));
    }

    @Test
    void testRegionBatchPayloadRejectsRegionCountLargerThanThePacket() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeByte(0x14);
        buf.writeVarInt(Integer.MAX_VALUE);

        assertThrows(DecoderException.class, () -> RegionBatchPayload.CODEC.decode(buf));
    }

    @Test
    void testRegionBatchPayloadRejectsNegativeRegionCount() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeByte(0x14);
        buf.writeVarInt(-1);

        assertThrows(DecoderException.class, () -> RegionBatchPayload.CODEC.decode(buf));
    }

    private static void writeRegionHeader(FriendlyByteBuf buf) {
        buf.writeUUID(UUID.randomUUID());
        buf.writeBoolean(false);
        buf.writeByte(0x01);
        buf.writeByte(0x00);
        buf.writeInt(0xFFFFFFFF);
    }

    @Test
    void testServerboundHandshakePayloadCodec() {
        ServerboundHandshakePayload original = new ServerboundHandshakePayload((byte) 0x01, (byte) 0x00, 1, "OK");

        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        ServerboundHandshakePayload.CODEC.encode(buf, original);
        ServerboundHandshakePayload decoded = ServerboundHandshakePayload.CODEC.decode(buf);

        assertEquals(original.packetType(), decoded.packetType());
        assertEquals(original.status(), decoded.status());
        assertEquals(original.serverProtocolVersion(), decoded.serverProtocolVersion());
        assertEquals(original.message(), decoded.message());
        assertTrue(decoded.accepted());
    }
}

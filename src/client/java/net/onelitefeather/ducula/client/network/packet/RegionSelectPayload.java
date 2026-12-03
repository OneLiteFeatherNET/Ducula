package net.onelitefeather.ducula.client.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

/**
 * Tells the server that the player selected a region with the select key.
 *
 * @param packetType always {@link #PACKET_TYPE}
 * @param regionId   the identifier of the selected region
 */
public record RegionSelectPayload(byte packetType, UUID regionId) implements CustomPacketPayload {

    public static final byte PACKET_TYPE = 0x20;

    private static final Identifier CHANNEL = Identifier.fromNamespaceAndPath("ducula", "region_select");

    public static final CustomPacketPayload.Type<RegionSelectPayload> PAYLOAD_TYPE =
            new CustomPacketPayload.Type<>(CHANNEL);

    public static final StreamCodec<FriendlyByteBuf, RegionSelectPayload> CODEC =
            CustomPacketPayload.codec(RegionSelectPayload::write, RegionSelectPayload::new);

    /**
     * Creates the payload for the selected region.
     *
     * @param regionId the identifier of the selected region
     */
    public RegionSelectPayload(UUID regionId) {
        this(PACKET_TYPE, regionId);
    }

    private RegionSelectPayload(final FriendlyByteBuf input) {
        this(input.readByte(), input.readUUID());
    }

    private void write(final FriendlyByteBuf output) {
        output.writeByte(this.packetType());
        output.writeUUID(this.regionId());
    }

    @Override
    public Type<RegionSelectPayload> type() {
        return PAYLOAD_TYPE;
    }
}

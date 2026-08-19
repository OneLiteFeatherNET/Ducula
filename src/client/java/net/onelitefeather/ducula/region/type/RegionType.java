package net.onelitefeather.ducula.region.type;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The {@link RegionType} enumeration represents each kind of region that is currently supported by the mod.
 * It contains the protocol id for each type, which is used to identify the region type in network communication.
 *
 * @author theEvilReaper
 * @version 1.0.0
 * @since 0.1.0
 */
public enum RegionType {

    POINT("point", (byte) 0x05),
    CUBOID("cuboid", (byte) 0x01),
    POLYGON("polygon", (byte) 0x02),
    CYLINDER("cylinder", (byte) 0x03),
    SPHERE("sphere", (byte) 0x04),
    CUSTOM("custom", (byte) 0x06);

    private static final RegionType[] VALUES = values();

    final String protocolId;
    final byte shapeType;

    /**
     * Constructs a region type with the given protocol id and shape type.
     *
     * @param protocolId the protocol id of the region type
     * @param shapeType the shape type byte
     */
    RegionType(@NotNull String protocolId, byte shapeType) {
        this.protocolId = protocolId;
        this.shapeType = shapeType;
    }

    public byte shapeType() {
        return shapeType;
    }

    /**
     * Returns the region type which matches with the given protocol id.
     *
     * @param protocolId the protocol id of the region type
     * @return the region type or null if no match was found
     */
    public static @Nullable RegionType byProtocolId(@NotNull String protocolId) {
        RegionType result = null;
        for (int i = 0; i < VALUES.length && result == null; i++) {
            RegionType current = VALUES[i];
            if (current.protocolId.equals(protocolId)) {
                result = current;
            }
        }
        return result;
    }

    /**
     * Returns the region type which matches with the given shape type byte.
     *
     * @param shapeType the shape type byte
     * @return the region type or null if no match was found
     */
    public static @Nullable RegionType byShapeType(byte shapeType) {
        for (RegionType current : VALUES) {
            if (current.shapeType == shapeType) {
                return current;
            }
        }
        return null;
    }
}

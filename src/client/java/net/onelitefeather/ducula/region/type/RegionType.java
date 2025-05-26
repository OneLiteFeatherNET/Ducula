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

    POINT("point"),
    CUBOID("cuboid");

    private static final RegionType[] VALUES = values();

    final String protocolId;

    /**
     * Returns the region type by the given protocol id.
     *
     * @param protocolId the protocol id of the region type
     */
    RegionType(@NotNull String protocolId) {
        this.protocolId = protocolId;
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
}

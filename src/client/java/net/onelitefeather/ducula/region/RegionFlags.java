package net.onelitefeather.ducula.region;

/**
 * Contains the bits of the flags byte which the server sends with every region.
 *
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
public final class RegionFlags {

    public static final byte HIGHLIGHT = 0x01;
    public static final byte TEMPORARY = 0x02;
    public static final byte LABELED = 0x04;
    public static final byte DISABLED = 0x08;
    /**
     * The region is drawn with its edges and light side walls only, without a bottom and top face.
     */
    public static final byte WALLS_ONLY = 0x10;
    /**
     * The region can be selected with the select key, the server decides what happens with the selection.
     */
    public static final byte SELECTABLE = 0x20;

    /**
     * Checks if the given flag is set in the flags.
     *
     * @param flags the flags of a region
     * @param flag  the flag to check
     * @return {@code true} if the flag is set
     */
    public static boolean has(byte flags, byte flag) {
        return (flags & flag) != 0;
    }

    private RegionFlags() {
    }
}

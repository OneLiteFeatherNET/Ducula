package net.onelitefeather.ducula.region;

import net.onelitefeather.ducula.region.shape.Shape;
import net.onelitefeather.ducula.region.type.RegionType;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.UUID;

/**
 * The {@link Region} interface represents a region between different points in a world of the game Minecraft.
 * It contains additional metadata about the region, which helps to render it in the world.
 *
 * @author theShadowsDust
 * @version 1.0.0
 * @since 0.1.0
 */
public sealed interface Region permits DuculaRegion {

    /**
     * Creates a new instance of the builder with the given type
     *
     * @param type of the region
     * @return the builder reference
     */
    @Contract(pure = true, value = "_ -> new")
    static Region.Builder builder(RegionType type) {
        return new RegionBuilder(type);
    }

    /**
     * Gets the unique identifier of the region.
     *
     * @return the UUID of the region
     */
    UUID id();

    /**
     * Gets the color of the region, which is used for rendering.
     *
     * @return the color of the region
     */
    Color color();

    /**
     * Gets the name of the region type.
     *
     * @return the name of the region type
     */
    RegionType type();

    /**
     * Gets the shape of the region, which defines its area in the world.
     *
     * @return the shape of the region
     */
    Shape shape();

    /**
     * Gets the label which is shown above the region.
     *
     * @return the label or {@code null} if the region has none
     */
    @Nullable String label();

    /**
     * Gets the flags of the region, see {@link RegionFlags}.
     *
     * @return the flags
     */
    byte flags();

    /**
     * Checks if the given flag is set for the region.
     *
     * @param flag the flag to check, see {@link RegionFlags}
     * @return {@code true} if the flag is set
     */
    default boolean hasFlag(byte flag) {
        return RegionFlags.has(flags(), flag);
    }

    /**
     * Gets the time when the highlight of the region last changed, used to fade the highlight in and out.
     * The highlight changes with the {@link RegionFlags#HIGHLIGHT} flag of the region or of its parent.
     *
     * @return the time in milliseconds or {@code 0} if the highlight never changed
     */
    long highlightChangedAt();

    /**
     * Gets the identifier of the parent region. A region is removed together with its parent and is highlighted
     * together with it.
     *
     * @return the identifier of the parent or {@code null} if the region has no parent
     */
    @Nullable UUID parentId();

    /**
     * Checks if the parent of the region is highlighted.
     *
     * @return {@code true} if the region has a highlighted parent
     */
    boolean parentHighlighted();

    /**
     * Checks if the region is highlighted, either by its own {@link RegionFlags#HIGHLIGHT} flag or by its parent.
     *
     * @return {@code true} if the region is highlighted
     */
    default boolean isHighlighted() {
        return hasFlag(RegionFlags.HIGHLIGHT) || parentHighlighted();
    }

    /**
     * Builder interface for constructing instances of {@link Region}.
     *
     * @author theShadowsDust
     * @version 1.0.0
     * @since 0.1.0
     */
    sealed interface Builder permits RegionBuilder {

        /**
         * Sets the unique identifier for the region.
         *
         * @param id the UUID of the region
         * @return this builder instance
         */
        @Contract("_ -> this")
        Region.Builder id(UUID id);

        /**
         * Sets the color for the region.
         *
         * @param color the color of the region
         * @return this builder instance
         */
        @Contract("_ -> this")
        Region.Builder color(Color color);

        /**
         * Sets the shape of the region.
         *
         * @param shape the shape of the region, which defines its area in the world
         * @return this builder instance
         */
        @Contract("_ -> this")
        Region.Builder shape(Shape shape);

        /**
         * Sets the label which is shown above the region.
         *
         * @param label the label or {@code null} for none
         * @return this builder instance
         */
        @Contract("_ -> this")
        Region.Builder label(@Nullable String label);

        /**
         * Sets the flags of the region.
         *
         * @param flags the flags, see {@link RegionFlags}
         * @return this builder instance
         */
        @Contract("_ -> this")
        Region.Builder flags(byte flags);

        /**
         * Sets the time when the highlight of the region last changed.
         *
         * @param highlightChangedAt the time in milliseconds or {@code 0} if it never changed
         * @return this builder instance
         */
        @Contract("_ -> this")
        Region.Builder highlightChangedAt(long highlightChangedAt);

        /**
         * Sets the identifier of the parent region.
         *
         * @param parentId the identifier of the parent or {@code null} if the region has no parent
         * @return this builder instance
         */
        @Contract("_ -> this")
        Region.Builder parentId(@Nullable UUID parentId);

        /**
         * Sets if the parent of the region is highlighted.
         *
         * @param parentHighlighted {@code true} if the parent is highlighted
         * @return this builder instance
         */
        @Contract("_ -> this")
        Region.Builder parentHighlighted(boolean parentHighlighted);

        /**
         * Builds the region instance with the specified properties.
         *
         * @return a new instance of {@link Region}
         */
        @Contract(pure = true)
        Region build();
    }
}
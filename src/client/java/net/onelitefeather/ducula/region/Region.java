package net.onelitefeather.ducula.region;

import net.onelitefeather.ducula.region.shape.Shape;
import net.onelitefeather.ducula.region.type.RegionType;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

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

    @Contract(pure = true, value = "_ -> new")
    static @NotNull Region.Builder builder(@NotNull RegionType type) {
        return new RegionBuilder(type);
    }

    /**
     * Gets the unique identifier of the region.
     *
     * @return the UUID of the region
     */
    @NotNull UUID id();

    /**
     * Gets the color of the region, which is used for rendering.
     *
     * @return the color of the region
     */
    @NotNull Color color();

    /**
     * Gets the name of the region type.
     *
     * @return the name of the region type
     */
    @NotNull RegionType type();

    /**
     * Gets the shape of the region, which defines its area in the world.
     *
     * @return the shape of the region
     */
    @NotNull Shape shape();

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
        @NotNull Region.Builder id(@NotNull UUID id);

        /**
         * Sets the color for the region.
         *
         * @param color the color of the region
         * @return this builder instance
         */
        @Contract("_ -> this")
        @NotNull Region.Builder color(@NotNull Color color);

        /**
         * Sets the shape of the region.
         *
         * @param shape the shape of the region, which defines its area in the world
         * @return this builder instance
         */
        @Contract("_ -> this")
        @NotNull Region.Builder shape(@NotNull Shape shape);

        /**
         * Builds the region instance with the specified properties.
         *
         * @return a new instance of {@link Region}
         */
        @Contract(pure = true)
        @NotNull Region build();
    }
}
package net.onelitefeather.ducula.region;

import net.onelitefeather.ducula.region.shape.Shape;
import net.onelitefeather.ducula.region.type.RegionType;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.UUID;

/**
 * The {@link DuculaRegion} is the implementation of the {@link Region} interface.
 *
 * @param id    the unique identifier of the region
 * @param type  the type of the region, which defines its behavior and properties
 * @param color the color of the region, used for rendering in the game
 * @param shape the shape of the region, which defines its area in the world
 * @author theEvilReaper
 * @version 1.0.0
 * @since 0.1.0
 */
public record DuculaRegion(
        @NotNull UUID id,
        @NotNull RegionType type,
        @NotNull Color color,
        @NotNull Shape shape
) implements Region {
}

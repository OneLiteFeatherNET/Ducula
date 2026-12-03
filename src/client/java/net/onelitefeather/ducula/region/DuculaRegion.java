package net.onelitefeather.ducula.region;

import net.onelitefeather.ducula.region.shape.Shape;
import net.onelitefeather.ducula.region.type.RegionType;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.UUID;

/**
 * The {@link DuculaRegion} is the implementation of the {@link Region} interface.
 *
 * @param id    the unique identifier of the region
 * @param type  the type of the region, which defines its behavior and properties
 * @param color the color of the region, used for rendering in the game
 * @param shape the shape of the region, which defines its area in the world
 * @param label the label which is shown above the region or {@code null}
 * @param flags the flags of the region, see {@link RegionFlags}
 * @param highlightChangedAt the time in milliseconds when the highlight last changed, {@code 0} if it never changed
 * @author theEvilReaper
 * @version 1.0.0
 * @since 0.1.0
 */
public record DuculaRegion(UUID id, RegionType type, Color color, Shape shape, @Nullable String label, byte flags, long highlightChangedAt, @Nullable UUID parentId, boolean parentHighlighted) implements Region {
}

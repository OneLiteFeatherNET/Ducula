package net.onelitefeather.ducula.region.shape;

import net.minecraft.util.math.Vec3i;
import org.jetbrains.annotations.NotNull;

/**
 * The {@link Intersect} interface is used to determine if a point intersects with a shape.
 *
 * @author theEvilReaper
 * @version 1.0.0
 * @since 0.1.0
 */
public interface Intersect {

    /**
     * Checks if the given point intersects with the shape.
     *
     * @param position the position to check
     * @return true if the point intersects with the shape, false otherwise
     */
    boolean intersect2D(@NotNull Vec3i position);

    /**
     * Checks if the given point intersects with the shape in 3D.
     *
     * @param position the position to check
     * @return true if the point intersects with the shape, false otherwise
     */
    boolean intersect3D(@NotNull Vec3i position);
}

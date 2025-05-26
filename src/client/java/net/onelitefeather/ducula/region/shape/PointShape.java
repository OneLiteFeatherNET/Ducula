package net.onelitefeather.ducula.region.shape;

import net.minecraft.util.math.Vec3i;
import org.jetbrains.annotations.NotNull;

/**
 * The {@link PointShape} class represents a point in 3D space as a shape.
 * It implements the {@link Shape} interface and provides methods to compare
 * with other shapes and check for intersection with a given position.
 *
 * @param position the position of the point in 3D space
 * @author theEvilReaper
 * @version 1.0.0
 * @since 0.1.0
 */
public record PointShape(@NotNull Vec3i position) implements Shape {
    @Override
    public int compareTo(@NotNull Shape o) {
        if (!(o instanceof PointShape(Vec3i position1))) {
            return -1; // or throw an exception if you prefer
        }
        return this.position.compareTo(position1);
    }

    @Override
    public boolean intersect2D(@NotNull Vec3i position) {
        return this.position.getX() == position.getX() &&
                this.position.getZ() == position.getZ();
    }

    @Override
    public boolean intersect3D(@NotNull Vec3i position) {
        return this.position.getX() == position.getX() &&
                this.position.getY() == position.getY() &&
                this.position.getZ() == position.getZ();
    }
}

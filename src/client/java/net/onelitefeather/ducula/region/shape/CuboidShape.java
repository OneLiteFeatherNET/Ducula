package net.onelitefeather.ducula.region.shape;

import net.minecraft.util.math.Vec3i;
import org.jetbrains.annotations.NotNull;

/**
 * The {@link CuboidShape} represents a 3D cuboid shape defined by its lower and upper corners.
 *
 * @param lower  the lower corner of the cuboid
 * @param upper  the upper corner of the cuboid
 * @param length the length of the cuboid along one dimension
 * @author theShadowDust
 * @version 1.0.0
 * @since 0.1.0
 */
public record CuboidShape(@NotNull Vec3i lower, @NotNull Vec3i upper, int length) implements Shape {
    @Override
    public int compareTo(@NotNull Shape o) {
        if (!(o instanceof CuboidShape cuboidShape)) {
            return -1; // or throw an exception if you prefer
        }
        int lowerComparison = this.lower.compareTo(cuboidShape.lower);
        if (lowerComparison != 0) {
            return lowerComparison;
        }
        return this.upper.compareTo(cuboidShape.upper);
    }

    @Override
    public boolean intersect2D(@NotNull Vec3i position) {
        return position.getX() >= lower.getX() && position.getX() <= upper.getX() &&
                position.getZ() >= lower.getZ() && position.getZ() <= upper.getZ();
    }

    @Override
    public boolean intersect3D(@NotNull Vec3i position) {
        return position.getX() >= lower.getX() && position.getX() <= upper.getX() &&
                position.getY() >= lower.getY() && position.getY() <= upper.getY() &&
                position.getZ() >= lower.getZ() && position.getZ() <= upper.getZ();
    }
}

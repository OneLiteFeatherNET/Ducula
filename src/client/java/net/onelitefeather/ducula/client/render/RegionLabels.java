package net.onelitefeather.ducula.client.render;

import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.onelitefeather.ducula.region.shape.CuboidShape;
import net.onelitefeather.ducula.region.shape.PointShape;
import net.onelitefeather.ducula.region.shape.PolygonShape;
import net.onelitefeather.ducula.region.shape.Shape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Decides where the label of a region is shown. Labels float above the middle of the top face of a shape.
 *
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
final class RegionLabels {

    // Distance between the top face and the label
    static final double HEIGHT_ABOVE_TOP = 0.25;
    // Labels further away from the camera are not shown
    static final double MAX_DISTANCE = 48;

    private static final double BLOCK_CENTER = 0.5;

    private RegionLabels() {
    }

    /**
     * Returns the position of the label for the given shape.
     *
     * @param shape the shape of the region
     * @return the position or {@code null} if the shape has no place for a label
     */
    static @Nullable Vec3 anchor(Shape shape) {
        return switch (shape) {
            case CuboidShape cuboid -> {
                Vec3i lower = cuboid.lower();
                Vec3i upper = cuboid.upper();
                yield new Vec3(
                        (lower.getX() + upper.getX() + 1) / 2.0,
                        Math.max(lower.getY(), upper.getY()) + 1 + HEIGHT_ABOVE_TOP,
                        (lower.getZ() + upper.getZ() + 1) / 2.0
                );
            }
            case PolygonShape polygon -> {
                List<Vec3i> vertices = polygon.vertices();
                if (vertices.isEmpty()) {
                    yield null;
                }
                double x = vertices.stream().mapToDouble(Vec3i::getX).average().orElse(0);
                double z = vertices.stream().mapToDouble(Vec3i::getZ).average().orElse(0);
                yield new Vec3(x + BLOCK_CENTER, Math.floor(polygon.yMax()) + 1 + HEIGHT_ABOVE_TOP, z + BLOCK_CENTER);
            }
            case PointShape point -> new Vec3(
                    point.position().getX() + BLOCK_CENTER,
                    point.position().getY() + 1 + HEIGHT_ABOVE_TOP,
                    point.position().getZ() + BLOCK_CENTER
            );
            default -> null;
        };
    }

    /**
     * Checks if a label is close enough to the camera to be shown.
     *
     * @param anchor the position of the label
     * @param camera the position of the camera
     * @return true if the label should be shown
     */
    static boolean isNearby(Vec3 anchor, Vec3 camera) {
        return anchor.distanceToSqr(camera) <= MAX_DISTANCE * MAX_DISTANCE;
    }
}

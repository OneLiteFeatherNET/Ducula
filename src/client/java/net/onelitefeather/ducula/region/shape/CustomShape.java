package net.onelitefeather.ducula.region.shape;

import net.minecraft.core.Vec3i;

import java.util.List;

/**
 * An open path through the given block positions, e.g. the corners of a polygon which is still being drawn.
 *
 * @param points the block positions in the order they are connected
 * @author theEvilReaper
 * @version 1.0.0
 * @since 0.1.0
 */
public record CustomShape(List<Vec3i> points) implements Shape {

    public CustomShape {
        points = List.copyOf(points);
    }

    @Override
    public int compareTo(Shape o) {
        if (!(o instanceof CustomShape other)) {
            return -1;
        }
        return Integer.compare(this.points.size(), other.points.size());
    }

    @Override
    public boolean intersect2D(Vec3i position) {
        return this.points.stream().anyMatch(point -> point.getX() == position.getX() && point.getZ() == position.getZ());
    }

    @Override
    public boolean intersect3D(Vec3i position) {
        return this.points.contains(position);
    }
}

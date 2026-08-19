package net.onelitefeather.ducula.region.shape;

import net.minecraft.core.Vec3i;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The {@link PolygonShape} represents a 2D polygonal area in the XZ plane, extruded vertically along the Y axis.
 *
 * @param vertices the list of boundary vertices in 3D space
 * @param yMin the lower Y boundary
 * @param yMax the upper Y boundary
 * @author theEvilReaper
 * @version 1.0.0
 * @since 0.1.0
 */
public record PolygonShape(
        List<Vec3i> vertices,
        double yMin,
        double yMax
) implements Shape {

    public PolygonShape(List<Vec3i> vertices, double height) {
        this(
                vertices,
                vertices.isEmpty() ? 0 : vertices.getFirst().getY(),
                vertices.isEmpty() ? 0 : vertices.getFirst().getY() + height
        );
    }

    @Override
    public int compareTo(Shape o) {
        if (!(o instanceof PolygonShape other)) {
            return -1;
        }
        return Integer.compare(this.vertices.size(), other.vertices.size());
    }

    @Override
    public boolean intersect2D(Vec3i position) {
        int n = vertices.size();
        if (n < 3) {
            return false;
        }
        boolean inside = false;
        double px = position.getX();
        double pz = position.getZ();
        for (int i = 0, j = n - 1; i < n; j = i++) {
            double xi = vertices.get(i).getX();
            double zi = vertices.get(i).getZ();
            double xj = vertices.get(j).getX();
            double zj = vertices.get(j).getZ();
            if (((zi > pz) != (zj > pz)) && (px < (xj - xi) * (pz - zi) / (zj - zi) + xi)) {
                inside = !inside;
            }
        }
        return inside;
    }

    @Override
    public boolean intersect3D(Vec3i position) {
        return position.getY() >= yMin && position.getY() <= yMax && intersect2D(position);
    }
}

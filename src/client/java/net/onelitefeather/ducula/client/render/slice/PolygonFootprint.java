package net.onelitefeather.ducula.client.render.slice;

import net.minecraft.core.Vec3i;

import java.util.ArrayList;
import java.util.List;

/**
 * Calculates the area of a polygon whose vertices are block positions. The corner blocks belong to the polygon,
 * so the outline runs around the blocks and not through their corners.
 */
final class PolygonFootprint {

    private static final float HALF_BLOCK = 0.5f;
    private static final float MIN_MITER = 0.1f;
    // Normals pointing in almost opposite directions belong to the tip of a dead end
    private static final float DEAD_END_DOT = -0.999f;

    record Point(float x, float z) {
    }

    private PolygonFootprint() {
    }

    /**
     * Returns the outline which encloses every block of the polygon. The vertices are moved to the block centers
     * and pushed half a block outwards, which matches the block edges for axis-aligned walls. The tip of a dead end,
     * where the outline runs back on the same line, gets two points so the last block of the dead end is enclosed.
     *
     * @param vertices the block positions of the corners
     * @return the outline in the same order as the vertices
     */
    static List<Point> outline(List<Vec3i> vertices) {
        int n = vertices.size();
        List<Point> centers = new ArrayList<>(n);
        for (Vec3i vertex : vertices) {
            centers.add(new Point(vertex.getX() + HALF_BLOCK, vertex.getZ() + HALF_BLOCK));
        }
        if (n < 3) {
            return centers;
        }

        float orientation = Math.signum(signedArea(centers));
        List<Point> outline = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            Point previous = centers.get((i + n - 1) % n);
            Point current = centers.get(i);
            Point next = centers.get((i + 1) % n);

            Point n1 = outwardNormal(previous, current, orientation);
            Point n2 = outwardNormal(current, next, orientation);
            if (isDeadEndTip(n1, n2)) {
                // The normals cancel each other out, so the tip is closed with a square cap
                float dx = -n1.z() * orientation;
                float dz = n1.x() * orientation;
                outline.add(new Point(
                        current.x() + (n1.x() + dx) * HALF_BLOCK,
                        current.z() + (n1.z() + dz) * HALF_BLOCK
                ));
                outline.add(new Point(
                        current.x() + (n2.x() + dx) * HALF_BLOCK,
                        current.z() + (n2.z() + dz) * HALF_BLOCK
                ));
                continue;
            }
            float miter = Math.max(1 + n1.x() * n2.x() + n1.z() * n2.z(), MIN_MITER);
            outline.add(new Point(
                    current.x() + (n1.x() + n2.x()) * HALF_BLOCK / miter,
                    current.z() + (n1.z() + n2.z()) * HALF_BLOCK / miter
            ));
        }
        return outline;
    }

    /**
     * Splits the outline into triangles, which also works for concave polygons like L-shaped rooms.
     *
     * @param outline the outline of the polygon
     * @return the triangles as indices into the outline
     */
    static List<int[]> triangulate(List<Point> outline) {
        List<int[]> triangles = new ArrayList<>();
        if (outline.size() < 3) {
            return triangles;
        }

        float orientation = Math.signum(signedArea(outline));
        List<Integer> remaining = new ArrayList<>();
        for (int i = 0; i < outline.size(); i++) {
            remaining.add(i);
        }

        while (remaining.size() > 3) {
            int ear = findEar(outline, remaining, orientation);
            if (ear < 0) {
                // Self-intersecting outline, the rest is filled as a fan
                break;
            }
            int size = remaining.size();
            triangles.add(new int[]{
                    remaining.get((ear + size - 1) % size),
                    remaining.get(ear),
                    remaining.get((ear + 1) % size)
            });
            remaining.remove(ear);
        }
        for (int i = 1; i < remaining.size() - 1; i++) {
            triangles.add(new int[]{remaining.getFirst(), remaining.get(i), remaining.get(i + 1)});
        }
        return triangles;
    }

    private static int findEar(List<Point> outline, List<Integer> remaining, float orientation) {
        int size = remaining.size();
        for (int i = 0; i < size; i++) {
            Point a = outline.get(remaining.get((i + size - 1) % size));
            Point b = outline.get(remaining.get(i));
            Point c = outline.get(remaining.get((i + 1) % size));
            if (cross(a, b, c) * orientation <= 0) {
                continue;
            }
            boolean empty = true;
            for (int j = 0; j < size && empty; j++) {
                int index = remaining.get(j);
                Point p = outline.get(index);
                if (p == a || p == b || p == c) continue;
                empty = !inside(p, a, b, c, orientation);
            }
            if (empty) {
                return i;
            }
        }
        return -1;
    }

    private static boolean inside(Point p, Point a, Point b, Point c, float orientation) {
        return cross(a, b, p) * orientation >= 0
                && cross(b, c, p) * orientation >= 0
                && cross(c, a, p) * orientation >= 0;
    }

    private static boolean isDeadEndTip(Point n1, Point n2) {
        boolean bothSet = (n1.x() != 0 || n1.z() != 0) && (n2.x() != 0 || n2.z() != 0);
        return bothSet && n1.x() * n2.x() + n1.z() * n2.z() < DEAD_END_DOT;
    }

    private static Point outwardNormal(Point from, Point to, float orientation) {
        float dx = to.x() - from.x();
        float dz = to.z() - from.z();
        float length = (float) Math.sqrt(dx * dx + dz * dz);
        if (length == 0) {
            return new Point(0, 0);
        }
        return new Point(dz / length * orientation, -dx / length * orientation);
    }

    private static float cross(Point a, Point b, Point c) {
        return (b.x() - a.x()) * (c.z() - a.z()) - (b.z() - a.z()) * (c.x() - a.x());
    }

    private static float signedArea(List<Point> points) {
        float area = 0;
        for (int i = 0, j = points.size() - 1; i < points.size(); j = i++) {
            area += points.get(j).x() * points.get(i).z() - points.get(i).x() * points.get(j).z();
        }
        return area / 2;
    }
}

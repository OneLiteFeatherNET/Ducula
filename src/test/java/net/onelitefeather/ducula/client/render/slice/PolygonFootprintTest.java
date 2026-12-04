package net.onelitefeather.ducula.client.render.slice;

import net.minecraft.core.Vec3i;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PolygonFootprintTest {

    private static final float EPSILON = 0.001f;

    private static final List<Vec3i> SQUARE = List.of(
            new Vec3i(0, 64, 0),
            new Vec3i(10, 64, 0),
            new Vec3i(10, 64, 10),
            new Vec3i(0, 64, 10)
    );

    private static final List<Vec3i> L_SHAPE = List.of(
            new Vec3i(0, 64, 0),
            new Vec3i(10, 64, 0),
            new Vec3i(10, 64, 4),
            new Vec3i(4, 64, 4),
            new Vec3i(4, 64, 10),
            new Vec3i(0, 64, 10)
    );

    @Test
    void outlineCoversTheCornerBlocksOfASquare() {
        assertOutline(List.of(
                new PolygonFootprint.Point(0, 0),
                new PolygonFootprint.Point(11, 0),
                new PolygonFootprint.Point(11, 11),
                new PolygonFootprint.Point(0, 11)
        ), PolygonFootprint.outline(SQUARE));
    }

    @Test
    void outlineDoesNotDependOnTheWindingOrder() {
        assertOutline(List.of(
                new PolygonFootprint.Point(0, 11),
                new PolygonFootprint.Point(11, 11),
                new PolygonFootprint.Point(11, 0),
                new PolygonFootprint.Point(0, 0)
        ), PolygonFootprint.outline(SQUARE.reversed()));
    }

    @Test
    void outlineCoversTheBlocksOfAnInnerCorner() {
        assertOutline(List.of(
                new PolygonFootprint.Point(0, 0),
                new PolygonFootprint.Point(11, 0),
                new PolygonFootprint.Point(11, 5),
                new PolygonFootprint.Point(5, 5),
                new PolygonFootprint.Point(5, 11),
                new PolygonFootprint.Point(0, 11)
        ), PolygonFootprint.outline(L_SHAPE));
    }

    @Test
    void triangulationFillsAConcavePolygonExactly() {
        List<PolygonFootprint.Point> outline = PolygonFootprint.outline(L_SHAPE);
        List<int[]> triangles = PolygonFootprint.triangulate(outline);

        assertEquals(outline.size() - 2, triangles.size());
        // 11 x 11 blocks without the 6 x 6 blocks of the notch
        assertEquals(85, triangles.stream().mapToDouble(triangle -> area(outline, triangle)).sum(), EPSILON);
    }

    @Test
    void triangulationWorksForBothWindingOrders() {
        List<PolygonFootprint.Point> outline = PolygonFootprint.outline(L_SHAPE.reversed());
        List<int[]> triangles = PolygonFootprint.triangulate(outline);

        assertEquals(85, triangles.stream().mapToDouble(triangle -> area(outline, triangle)).sum(), EPSILON);
    }

    @Test
    void outlineEnclosesADeadEndInTheMiddleOfAWall() {
        // A ladder shaft at (5,-1), the outline leaves the wall at (5,0) and returns to it
        List<Vec3i> shaft = List.of(
                new Vec3i(0, 64, 0),
                new Vec3i(5, 64, 0),
                new Vec3i(5, 64, -1),
                new Vec3i(5, 64, 0),
                new Vec3i(10, 64, 0),
                new Vec3i(10, 64, 10),
                new Vec3i(0, 64, 10)
        );

        assertOutline(List.of(
                new PolygonFootprint.Point(0, 0),
                new PolygonFootprint.Point(5, 0),
                new PolygonFootprint.Point(5, -1),
                new PolygonFootprint.Point(6, -1),
                new PolygonFootprint.Point(6, 0),
                new PolygonFootprint.Point(11, 0),
                new PolygonFootprint.Point(11, 11),
                new PolygonFootprint.Point(0, 11)
        ), PolygonFootprint.outline(shaft));
    }

    @Test
    void outlineEnclosesADeadEndAlongAWall() {
        // The top wall runs on to (12,0) and comes back to (10,0)
        List<Vec3i> ledge = List.of(
                new Vec3i(0, 64, 0),
                new Vec3i(12, 64, 0),
                new Vec3i(10, 64, 0),
                new Vec3i(10, 64, 10),
                new Vec3i(0, 64, 10)
        );

        assertOutline(List.of(
                new PolygonFootprint.Point(0, 0),
                new PolygonFootprint.Point(13, 0),
                new PolygonFootprint.Point(13, 1),
                new PolygonFootprint.Point(11, 1),
                new PolygonFootprint.Point(11, 11),
                new PolygonFootprint.Point(0, 11)
        ), PolygonFootprint.outline(ledge));
    }

    @Test
    void triangulationFillsADeadEnd() {
        List<Vec3i> shaft = List.of(
                new Vec3i(0, 64, 0),
                new Vec3i(5, 64, 0),
                new Vec3i(5, 64, -3),
                new Vec3i(5, 64, 0),
                new Vec3i(10, 64, 0),
                new Vec3i(10, 64, 10),
                new Vec3i(0, 64, 10)
        );
        List<PolygonFootprint.Point> outline = PolygonFootprint.outline(shaft);
        List<int[]> triangles = PolygonFootprint.triangulate(outline);

        assertEquals(outline.size() - 2, triangles.size());
        // 11 x 11 blocks and the 3 blocks of the shaft
        assertEquals(124, triangles.stream().mapToDouble(triangle -> area(outline, triangle)).sum(), EPSILON);
    }

    private static void assertOutline(List<PolygonFootprint.Point> expected, List<PolygonFootprint.Point> actual) {
        assertEquals(expected.size(), actual.size());
        for (int i = 0; i < expected.size(); i++) {
            assertEquals(expected.get(i).x(), actual.get(i).x(), EPSILON, "x of point " + i);
            assertEquals(expected.get(i).z(), actual.get(i).z(), EPSILON, "z of point " + i);
        }
    }

    private static double area(List<PolygonFootprint.Point> outline, int[] triangle) {
        PolygonFootprint.Point a = outline.get(triangle[0]);
        PolygonFootprint.Point b = outline.get(triangle[1]);
        PolygonFootprint.Point c = outline.get(triangle[2]);
        return Math.abs((b.x() - a.x()) * (c.z() - a.z()) - (c.x() - a.x()) * (b.z() - a.z())) / 2.0;
    }
}

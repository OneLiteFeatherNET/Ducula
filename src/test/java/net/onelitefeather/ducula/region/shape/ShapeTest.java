package net.onelitefeather.ducula.region.shape;

import net.minecraft.util.math.Vec3i;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShapeTest {

    @Test
    void testPointShape() {
        Shape pointShape = new PointShape(new Vec3i(10, 10, 10));
        assertNotNull(pointShape);
        assertInstanceOf(PointShape.class, pointShape);

        PointShape anotherPointShape = new PointShape(new Vec3i(10, 10, 11));

        assertNotEquals(pointShape, anotherPointShape);

        assertEquals(-1, pointShape.compareTo(anotherPointShape));

        CuboidShape invalidShape = new CuboidShape(new Vec3i(0, 0, 0), new Vec3i(1, 1, 1), 1);
        assertEquals(-1, pointShape.compareTo(invalidShape));

        assertTrue(pointShape.intersect2D(new Vec3i(10, 10, 10)));
        assertFalse(pointShape.intersect2D(anotherPointShape.position()));

        assertTrue(pointShape.intersect3D(new Vec3i(10, 10, 10)));

    }

}
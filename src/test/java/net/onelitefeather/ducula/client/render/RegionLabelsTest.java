package net.onelitefeather.ducula.client.render;

import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.onelitefeather.ducula.region.shape.CuboidShape;
import net.onelitefeather.ducula.region.shape.CustomShape;
import net.onelitefeather.ducula.region.shape.PointShape;
import net.onelitefeather.ducula.region.shape.PolygonShape;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegionLabelsTest {

    private static final double EPSILON = 0.001;

    @Test
    void singleBlockLabelSitsAboveTheBlockCenter() {
        Vec3 anchor = RegionLabels.anchor(new CuboidShape(new Vec3i(3, 64, 5), new Vec3i(3, 64, 5), 0));

        assertAnchor(anchor, 3.5, 65, 5.5);
    }

    @Test
    void cuboidLabelSitsAboveTheMiddleOfTheTopFace() {
        Vec3 anchor = RegionLabels.anchor(new CuboidShape(new Vec3i(0, 64, 0), new Vec3i(3, 66, 1), 3));

        assertAnchor(anchor, 2, 67, 1);
    }

    @Test
    void polygonLabelSitsAboveTheMiddleOfItsCorners() {
        Vec3 anchor = RegionLabels.anchor(new PolygonShape(List.of(
                new Vec3i(0, 64, 0), new Vec3i(10, 64, 0), new Vec3i(10, 64, 6), new Vec3i(0, 64, 6)
        ), 64, 67));

        assertAnchor(anchor, 5.5, 68, 3.5);
    }

    @Test
    void pointLabelSitsAboveTheBlock() {
        Vec3 anchor = RegionLabels.anchor(new PointShape(new Vec3i(1, 70, 2)));

        assertAnchor(anchor, 1.5, 71, 2.5);
    }

    @Test
    void pathsHaveNoLabel() {
        assertNull(RegionLabels.anchor(new CustomShape(List.of(new Vec3i(0, 64, 0), new Vec3i(4, 64, 0)))));
    }

    @Test
    void labelsAreOnlyShownNearby() {
        Vec3 camera = new Vec3(0, 64, 0);

        assertTrue(RegionLabels.isNearby(new Vec3(RegionLabels.MAX_DISTANCE - 1, 64, 0), camera));
        assertFalse(RegionLabels.isNearby(new Vec3(RegionLabels.MAX_DISTANCE + 1, 64, 0), camera));
    }

    private static void assertAnchor(Vec3 anchor, double x, double top, double z) {
        assertEquals(x, anchor.x, EPSILON);
        assertEquals(top + RegionLabels.HEIGHT_ABOVE_TOP, anchor.y, EPSILON);
        assertEquals(z, anchor.z, EPSILON);
    }
}

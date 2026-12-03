package net.onelitefeather.ducula.client.service;

import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.RegionFlags;
import net.onelitefeather.ducula.region.shape.CuboidShape;
import net.onelitefeather.ducula.region.shape.PointShape;
import net.onelitefeather.ducula.region.shape.PolygonShape;
import net.onelitefeather.ducula.region.shape.Shape;
import net.onelitefeather.ducula.region.type.RegionType;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegionTargetingTest {

    private static final Vec3 EYE = new Vec3(0.5, 65.5, 0.5);
    private static final Vec3 NORTH = new Vec3(0, 0, -1);

    private static Region region(RegionType type, Shape shape, byte flags) {
        return Region.builder(type).id(UUID.randomUUID()).color(Color.MAGENTA).shape(shape).flags(flags).build();
    }

    private static Region marker(int z) {
        return region(RegionType.POINT, new PointShape(new Vec3i(0, 65, z)), RegionFlags.SELECTABLE);
    }

    @Test
    void theNearestSelectableRegionInTheViewIsHit() {
        Region near = marker(-3);
        Region far = marker(-8);

        assertEquals(near, RegionTargeting.target(List.of(far, near), EYE, NORTH).orElseThrow());
    }

    @Test
    void regionsWithoutTheSelectableFlagAreIgnored() {
        Region room = region(RegionType.POINT, new PointShape(new Vec3i(0, 65, -3)), (byte) 0);
        Region marker = marker(-8);

        assertEquals(marker, RegionTargeting.target(List.of(room, marker), EYE, NORTH).orElseThrow());
    }

    @Test
    void aRegionBesideTheViewIsNotHit() {
        Region marker = region(RegionType.POINT, new PointShape(new Vec3i(2, 65, -3)), RegionFlags.SELECTABLE);

        assertTrue(RegionTargeting.target(List.of(marker), EYE, NORTH).isEmpty());
    }

    @Test
    void aRegionBeyondTheReachIsNotHit() {
        Region marker = marker(-(int) RegionTargeting.REACH_DISTANCE - 2);

        assertTrue(RegionTargeting.target(List.of(marker), EYE, NORTH).isEmpty());
    }

    @Test
    void theWholeBlocksOfACuboidCanBeHit() {
        // The view passes the upper block of the door, which belongs to the cuboid as well
        Region door = region(RegionType.CUBOID, new CuboidShape(new Vec3i(0, 64, -4), new Vec3i(0, 65, -4), 0), RegionFlags.SELECTABLE);

        assertEquals(door, RegionTargeting.target(List.of(door), EYE, NORTH).orElseThrow());
    }

    @Test
    void shapesWithoutBlocksCanNotBeSelected() {
        Region polygon = region(RegionType.POLYGON, new PolygonShape(List.of(
                new Vec3i(-2, 64, -2), new Vec3i(2, 64, -2), new Vec3i(2, 64, -6)), 3), RegionFlags.SELECTABLE);

        assertTrue(RegionTargeting.target(List.of(polygon), EYE, NORTH).isEmpty());
    }
}

package net.onelitefeather.ducula.client.service;

import net.minecraft.core.Vec3i;
import net.onelitefeather.ducula.client.network.packet.RegionAddPayload;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.RegionFlags;
import net.onelitefeather.ducula.region.shape.CuboidShape;
import net.onelitefeather.ducula.region.shape.CustomShape;
import net.onelitefeather.ducula.region.shape.PointShape;
import net.onelitefeather.ducula.region.shape.PolygonShape;
import net.onelitefeather.ducula.region.type.RegionType;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RegionStoreServiceTest {

    private RegionStoreService regionStore;

    @BeforeEach
    void setUp() {
        regionStore = new RegionStoreService();
    }

    @Test
    void testAddAndRetrieveRegion() {
        UUID id = UUID.randomUUID();
        Region region = Region.builder(RegionType.CUBOID)
                .id(id)
                .color(Color.RED)
                .shape(new CuboidShape(new Vec3i(0, 0, 0), new Vec3i(10, 10, 10), 10))
                .build();

        regionStore.add(region);

        assertEquals(1, regionStore.size());
        assertTrue(regionStore.get(id).isPresent());
        assertEquals(region, regionStore.get(id).get());
    }

    @Test
    void testRemoveRegion() {
        UUID id = UUID.randomUUID();
        Region region = Region.builder(RegionType.POINT)
                .id(id)
                .color(Color.BLUE)
                .shape(new PointShape(new Vec3i(5, 5, 5)))
                .build();

        regionStore.add(region);
        assertEquals(1, regionStore.size());

        regionStore.remove(id);
        assertEquals(0, regionStore.size());
        assertFalse(regionStore.get(id).isPresent());
    }

    @Test
    void testClearRegions() {
        regionStore.add(Region.builder(RegionType.POINT).id(UUID.randomUUID()).color(Color.GREEN).shape(new PointShape(new Vec3i(1, 1, 1))).build());
        regionStore.add(Region.builder(RegionType.POINT).id(UUID.randomUUID()).color(Color.YELLOW).shape(new PointShape(new Vec3i(2, 2, 2))).build());

        assertEquals(2, regionStore.size());
        regionStore.clear();
        assertEquals(0, regionStore.size());
    }

    @Test
    void testAddAndBuildCuboidPayload() {
        UUID id = UUID.randomUUID();
        double[] points = {0.0, 0.0, 0.0, 10.0, 20.0, 30.0};
        RegionAddPayload payload = new RegionAddPayload(
                (byte) 0x10,
                id,
                null,
                (byte) 0x01, // Cuboid / AABB
                (byte) 0x00,
                Color.CYAN.getRGB(),
                2,
                points,
                new byte[0]
        );

        regionStore.addAndBuild(payload);

        assertEquals(1, regionStore.size());
        Region region = regionStore.get(id).orElse(null);
        assertNotNull(region);
        assertEquals(id, region.id());
        assertEquals(RegionType.CUBOID, region.type());
        assertInstanceOf(CuboidShape.class, region.shape());

        CuboidShape cuboid = (CuboidShape) region.shape();
        assertEquals(new Vec3i(0, 0, 0), cuboid.lower());
        assertEquals(new Vec3i(10, 20, 30), cuboid.upper());
    }

    @Test
    void testAddAndBuildPointPayload() {
        UUID id = UUID.randomUUID();
        double[] points = {15.0, 64.0, -20.0};
        RegionAddPayload payload = new RegionAddPayload(
                (byte) 0x10,
                id,
                null,
                (byte) 0x05, // Point
                (byte) 0x00,
                Color.MAGENTA.getRGB(),
                1,
                points,
                new byte[0]
        );

        regionStore.addAndBuild(payload);

        assertEquals(1, regionStore.size());
        Region region = regionStore.get(id).orElse(null);
        assertNotNull(region);
        assertEquals(RegionType.POINT, region.type());
        assertInstanceOf(PointShape.class, region.shape());

        PointShape point = (PointShape) region.shape();
        assertEquals(new Vec3i(15, 64, -20), point.position());
    }

    @Test
    void testAddAndBuildPolygonPayload() {
        UUID id = UUID.randomUUID();
        double[] points = {
                0.0, 64.0, 0.0,
                10.0, 64.0, 0.0,
                10.0, 64.0, 10.0,
                0.0, 64.0, 10.0
        };
        RegionAddPayload payload = new RegionAddPayload(
                (byte) 0x10,
                id,
                null,
                (byte) 0x02, // Polygon
                (byte) 0x04,
                Color.GREEN.getRGB(),
                4,
                points,
                "Floor".getBytes()
        );

        regionStore.addAndBuild(payload);

        assertEquals(1, regionStore.size());
        Region region = regionStore.get(id).orElse(null);
        assertNotNull(region);
        assertEquals(RegionType.POLYGON, region.type());
        assertInstanceOf(PolygonShape.class, region.shape());

        PolygonShape polygon = (PolygonShape) region.shape();
        assertEquals(4, polygon.vertices().size());
        assertEquals(64.0, polygon.yMin());
        assertEquals(64.0, polygon.yMax());
    }

    @Test
    void testPolygonPayloadWithBottomAndTopPointsKeepsEachCornerOnce() {
        PolygonShape polygon = buildPolygon(
                0.0, 64.0, 0.0,
                10.0, 64.0, 0.0,
                10.0, 64.0, 10.0,
                0.0, 64.0, 10.0,
                0.0, 67.0, 0.0,
                10.0, 67.0, 0.0,
                10.0, 67.0, 10.0,
                0.0, 67.0, 10.0
        );

        assertEquals(List.of(
                new Vec3i(0, 64, 0),
                new Vec3i(10, 64, 0),
                new Vec3i(10, 64, 10),
                new Vec3i(0, 64, 10)
        ), polygon.vertices());
        assertEquals(64.0, polygon.yMin());
        assertEquals(67.0, polygon.yMax());
    }

    @Test
    void testPolygonPayloadKeepsTheVertexOrder() {
        PolygonShape polygon = buildPolygon(
                0.0, 64.0, 0.0,
                10.0, 64.0, 0.0,
                10.0, 64.0, 4.0,
                4.0, 64.0, 4.0,
                4.0, 64.0, 10.0,
                0.0, 64.0, 10.0
        );

        assertEquals(List.of(
                new Vec3i(0, 64, 0),
                new Vec3i(10, 64, 0),
                new Vec3i(10, 64, 4),
                new Vec3i(4, 64, 4),
                new Vec3i(4, 64, 10),
                new Vec3i(0, 64, 10)
        ), polygon.vertices());
    }

    @Test
    void testPolygonPayloadKeepsACornerWhichTheOutlineVisitsTwice() {
        // A ladder shaft at (5,-1), the outline returns to (5,0) at the end of the dead end
        PolygonShape polygon = buildPolygon(
                0.0, 64.0, 0.0,
                5.0, 64.0, 0.0,
                5.0, 64.0, -1.0,
                5.0, 64.0, 0.0,
                10.0, 64.0, 0.0,
                10.0, 64.0, 10.0,
                0.0, 64.0, 10.0,
                0.0, 67.0, 0.0,
                5.0, 67.0, 0.0,
                5.0, 67.0, -1.0,
                5.0, 67.0, 0.0,
                10.0, 67.0, 0.0,
                10.0, 67.0, 10.0,
                0.0, 67.0, 10.0
        );

        assertEquals(List.of(
                new Vec3i(0, 64, 0),
                new Vec3i(5, 64, 0),
                new Vec3i(5, 64, -1),
                new Vec3i(5, 64, 0),
                new Vec3i(10, 64, 0),
                new Vec3i(10, 64, 10),
                new Vec3i(0, 64, 10)
        ), polygon.vertices());
        assertEquals(67.0, polygon.yMax());
    }

    private PolygonShape buildPolygon(double... points) {
        UUID id = UUID.randomUUID();
        regionStore.addAndBuild(new RegionAddPayload(
                (byte) 0x10,
                id,
                null,
                (byte) 0x02,
                (byte) 0x04,
                Color.GREEN.getRGB(),
                points.length / 3,
                points,
                "Room".getBytes()
        ));
        Region region = regionStore.get(id).orElseThrow();
        return (PolygonShape) region.shape();
    }

    @Test
    void testAddAndBuildCustomPayloadKeepsAllPointsInOrder() {
        UUID id = UUID.randomUUID();
        double[] points = {
                0.0, 64.0, 0.0,
                5.0, 64.0, 0.0,
                5.0, 64.0, 3.0
        };
        regionStore.addAndBuild(new RegionAddPayload(
                (byte) 0x10, id, null, (byte) 0x06, (byte) 0x02, Color.BLUE.getRGB(), 3, points, new byte[0]
        ));

        Region region = regionStore.get(id).orElseThrow();
        assertEquals(RegionType.CUSTOM, region.type());
        assertInstanceOf(CustomShape.class, region.shape());
        assertEquals(List.of(
                new Vec3i(0, 64, 0),
                new Vec3i(5, 64, 0),
                new Vec3i(5, 64, 3)
        ), ((CustomShape) region.shape()).points());
    }

    @Test
    void testAddAndBuildLabeledPayloadKeepsTheLabel() {
        UUID id = UUID.randomUUID();
        double[] points = {2.0, 64.0, 3.0, 2.0, 64.0, 3.0};
        regionStore.addAndBuild(new RegionAddPayload(
                (byte) 0x10, id, null, (byte) 0x01, (byte) 0x06, Color.BLUE.getRGB(), 2, points,
                "#2 Küche".getBytes(StandardCharsets.UTF_8)
        ));

        assertEquals("#2 Küche", regionStore.get(id).orElseThrow().label());
    }

    @Test
    void testAddAndBuildIgnoresMetadataWithoutLabelFlag() {
        UUID id = UUID.randomUUID();
        double[] points = {2.0, 64.0, 3.0, 2.0, 64.0, 3.0};
        regionStore.addAndBuild(new RegionAddPayload(
                (byte) 0x10, id, null, (byte) 0x01, (byte) 0x02, Color.BLUE.getRGB(), 2, points,
                "#2".getBytes(StandardCharsets.UTF_8)
        ));

        assertNull(regionStore.get(id).orElseThrow().label());
    }

    @Test
    void testAddAndBuildKeepsTheFlags() {
        UUID id = UUID.randomUUID();
        double[] points = {2.0, 64.0, 3.0, 2.0, 64.0, 3.0};
        byte flags = RegionFlags.LABELED | RegionFlags.WALLS_ONLY;
        regionStore.addAndBuild(new RegionAddPayload(
                (byte) 0x10, id, null, (byte) 0x01, flags, Color.BLUE.getRGB(), 2, points,
                "Room".getBytes(StandardCharsets.UTF_8)
        ));

        Region region = regionStore.get(id).orElseThrow();
        assertEquals(flags, region.flags());
        assertTrue(region.hasFlag(RegionFlags.WALLS_ONLY));
        assertFalse(region.hasFlag(RegionFlags.HIGHLIGHT));
    }

    @Test
    void testNewRegionHasNoHighlightChange() {
        UUID id = UUID.randomUUID();
        regionStore.addAndBuild(roomPayload(id, RegionFlags.HIGHLIGHT));

        assertEquals(0, regionStore.get(id).orElseThrow().highlightChangedAt());
    }

    @Test
    void testChangedHighlightIsRemembered() {
        UUID id = UUID.randomUUID();
        regionStore.addAndBuild(roomPayload(id, (byte) 0));
        long before = System.currentTimeMillis();

        regionStore.addAndBuild(roomPayload(id, RegionFlags.HIGHLIGHT));

        assertTrue(regionStore.get(id).orElseThrow().highlightChangedAt() >= before);
    }

    @Test
    void testSameHighlightKeepsTheTimeOfTheChange() {
        UUID id = UUID.randomUUID();
        regionStore.addAndBuild(roomPayload(id, (byte) 0));
        regionStore.addAndBuild(roomPayload(id, RegionFlags.HIGHLIGHT));
        long changedAt = regionStore.get(id).orElseThrow().highlightChangedAt();

        regionStore.addAndBuild(roomPayload(id, RegionFlags.HIGHLIGHT));

        assertEquals(changedAt, regionStore.get(id).orElseThrow().highlightChangedAt());
    }

    private static RegionAddPayload roomPayload(UUID id, byte flags) {
        double[] points = {2.0, 64.0, 3.0, 2.0, 64.0, 3.0};
        return new RegionAddPayload((byte) 0x10, id, null, (byte) 0x01, flags, Color.BLUE.getRGB(), 2, points, new byte[0]);
    }

    @Test
    void testAddAndBuildIgnoresAnEmptyLabel() {
        UUID id = UUID.randomUUID();
        double[] points = {2.0, 64.0, 3.0, 2.0, 64.0, 3.0};
        regionStore.addAndBuild(new RegionAddPayload(
                (byte) 0x10, id, null, (byte) 0x01, (byte) 0x04, Color.BLUE.getRGB(), 2, points, new byte[0]
        ));

        assertNull(regionStore.get(id).orElseThrow().label());
    }

    private static RegionAddPayload markerPayload(UUID id, @Nullable UUID parentId) {
        return new RegionAddPayload((byte) 0x10, id, parentId, (byte) 0x05, (byte) 0, Color.MAGENTA.getRGB(), 1, new double[]{2, 64, 3}, new byte[0]);
    }

    @Test
    void testRemoveAlsoRemovesTheChildrenAndTheirChildren() {
        UUID room = UUID.randomUUID();
        UUID marker = UUID.randomUUID();
        UUID nested = UUID.randomUUID();
        UUID other = UUID.randomUUID();
        regionStore.addAndBuild(roomPayload(room, (byte) 0));
        regionStore.addAndBuild(markerPayload(marker, room));
        regionStore.addAndBuild(markerPayload(nested, marker));
        regionStore.addAndBuild(markerPayload(other, null));

        regionStore.remove(room);

        assertEquals(1, regionStore.size());
        assertTrue(regionStore.get(other).isPresent());
    }

    @Test
    void testReplacingTheParentKeepsTheChildren() {
        UUID room = UUID.randomUUID();
        UUID marker = UUID.randomUUID();
        regionStore.addAndBuild(roomPayload(room, (byte) 0));
        regionStore.addAndBuild(markerPayload(marker, room));

        regionStore.addAndBuild(roomPayload(room, RegionFlags.HIGHLIGHT));

        assertEquals(room, regionStore.get(marker).orElseThrow().parentId());
        assertEquals(2, regionStore.size());
    }

    @Test
    void testChildOfAHighlightedParentIsHighlighted() {
        UUID room = UUID.randomUUID();
        UUID marker = UUID.randomUUID();
        regionStore.addAndBuild(roomPayload(room, RegionFlags.HIGHLIGHT));

        regionStore.addAndBuild(markerPayload(marker, room));

        Region child = regionStore.get(marker).orElseThrow();
        assertTrue(child.isHighlighted());
        assertFalse(child.hasFlag(RegionFlags.HIGHLIGHT));
        assertEquals(0, child.highlightChangedAt());
    }

    @Test
    void testChildWhichArrivesBeforeItsParentGetsTheHighlight() {
        UUID room = UUID.randomUUID();
        UUID marker = UUID.randomUUID();

        regionStore.readBatch(List.of(markerPayload(marker, room), roomPayload(room, RegionFlags.HIGHLIGHT)));

        assertTrue(regionStore.get(marker).orElseThrow().isHighlighted());
    }

    @Test
    void testHighlightingTheParentHighlightsTheChildrenWithTheSameFade() {
        UUID room = UUID.randomUUID();
        UUID marker = UUID.randomUUID();
        UUID nested = UUID.randomUUID();
        regionStore.addAndBuild(roomPayload(room, (byte) 0));
        regionStore.addAndBuild(markerPayload(marker, room));
        regionStore.addAndBuild(markerPayload(nested, marker));

        regionStore.addAndBuild(roomPayload(room, RegionFlags.HIGHLIGHT));

        long changedAt = regionStore.get(room).orElseThrow().highlightChangedAt();
        assertTrue(changedAt > 0);
        for (UUID id : List.of(marker, nested)) {
            Region child = regionStore.get(id).orElseThrow();
            assertTrue(child.isHighlighted());
            assertEquals(changedAt, child.highlightChangedAt());
        }
    }

    @Test
    void testRemovingTheHighlightOfTheParentRemovesItFromTheChildren() {
        UUID room = UUID.randomUUID();
        UUID marker = UUID.randomUUID();
        regionStore.addAndBuild(roomPayload(room, RegionFlags.HIGHLIGHT));
        regionStore.addAndBuild(markerPayload(marker, room));

        regionStore.addAndBuild(roomPayload(room, (byte) 0));

        Region child = regionStore.get(marker).orElseThrow();
        assertFalse(child.isHighlighted());
        assertEquals(regionStore.get(room).orElseThrow().highlightChangedAt(), child.highlightChangedAt());
    }

    @Test
    void testReadBatch() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        RegionAddPayload p1 = new RegionAddPayload((byte) 0x10, id1, null, (byte) 0x05, (byte) 0, 0xFF0000, 1, new double[]{1, 2, 3}, new byte[0]);
        RegionAddPayload p2 = new RegionAddPayload((byte) 0x10, id2, null, (byte) 0x05, (byte) 0, 0x00FF00, 1, new double[]{4, 5, 6}, new byte[0]);

        regionStore.readBatch(List.of(p1, p2));

        assertEquals(2, regionStore.size());
        assertTrue(regionStore.get(id1).isPresent());
        assertTrue(regionStore.get(id2).isPresent());
    }

    private static final int CHAIN_LENGTH = 20_000;

    private List<UUID> buildChain() {
        List<UUID> chain = new java.util.ArrayList<>(CHAIN_LENGTH);
        UUID root = UUID.randomUUID();
        chain.add(root);
        regionStore.addAndBuild(roomPayload(root, (byte) 0));
        for (int i = 1; i < CHAIN_LENGTH; i++) {
            UUID child = UUID.randomUUID();
            regionStore.addAndBuild(markerPayload(child, chain.getLast()));
            chain.add(child);
        }
        return chain;
    }

    @Test
    void testRemovingTheRootOfALongChainRemovesTheWholeChain() {
        List<UUID> chain = buildChain();

        regionStore.remove(chain.getFirst());

        assertEquals(0, regionStore.size());
    }

    @Test
    void testHighlightingTheRootOfALongChainHighlightsTheLastRegion() {
        List<UUID> chain = buildChain();

        regionStore.addAndBuild(roomPayload(chain.getFirst(), RegionFlags.HIGHLIGHT));

        assertTrue(regionStore.get(chain.getLast()).orElseThrow().isHighlighted());
    }

    @Test
    void testRemovedChildIsNoLongerUpdatedByItsParent() {
        UUID room = UUID.randomUUID();
        UUID marker = UUID.randomUUID();
        regionStore.addAndBuild(roomPayload(room, (byte) 0));
        regionStore.addAndBuild(markerPayload(marker, room));
        regionStore.remove(marker);

        regionStore.addAndBuild(roomPayload(room, RegionFlags.HIGHLIGHT));

        assertEquals(1, regionStore.size());
        assertTrue(regionStore.get(marker).isEmpty());
    }

    @Test
    void testChildWhichMovesToAnotherParentIsNoLongerRemovedWithTheOldOne() {
        UUID oldRoom = UUID.randomUUID();
        UUID newRoom = UUID.randomUUID();
        UUID marker = UUID.randomUUID();
        regionStore.addAndBuild(roomPayload(oldRoom, (byte) 0));
        regionStore.addAndBuild(roomPayload(newRoom, (byte) 0));
        regionStore.addAndBuild(markerPayload(marker, oldRoom));
        regionStore.addAndBuild(markerPayload(marker, newRoom));

        regionStore.remove(oldRoom);

        assertTrue(regionStore.get(marker).isPresent());
    }

    @Test
    void testPolygonWithTooManyCornersIsRejected() {
        int corners = RegionStoreService.MAX_POLYGON_CORNERS + 1;
        double[] points = new double[corners * 3];
        for (int i = 0; i < corners; i++) {
            double angle = 2 * Math.PI * i / corners;
            points[i * 3] = Math.round(Math.cos(angle) * 10_000);
            points[i * 3 + 1] = 64;
            points[i * 3 + 2] = Math.round(Math.sin(angle) * 10_000);
        }
        UUID id = UUID.randomUUID();

        regionStore.addAndBuild(new RegionAddPayload((byte) 0x10, id, null, (byte) 0x02, (byte) 0, Color.GREEN.getRGB(), corners, points, new byte[0]));

        assertTrue(regionStore.get(id).isEmpty());
    }

    @Test
    void testPolygonWithTheMaximumOfCornersIsAccepted() {
        int corners = RegionStoreService.MAX_POLYGON_CORNERS;
        double[] points = new double[corners * 3];
        for (int i = 0; i < corners; i++) {
            double angle = 2 * Math.PI * i / corners;
            points[i * 3] = Math.round(Math.cos(angle) * 10_000);
            points[i * 3 + 1] = 64;
            points[i * 3 + 2] = Math.round(Math.sin(angle) * 10_000);
        }
        UUID id = UUID.randomUUID();

        regionStore.addAndBuild(new RegionAddPayload((byte) 0x10, id, null, (byte) 0x02, (byte) 0, Color.GREEN.getRGB(), corners, points, new byte[0]));

        assertEquals(corners, ((PolygonShape) regionStore.get(id).orElseThrow().shape()).vertices().size());
    }
}

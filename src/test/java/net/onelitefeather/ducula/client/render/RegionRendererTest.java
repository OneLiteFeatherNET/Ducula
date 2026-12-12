package net.onelitefeather.ducula.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Vec3i;
import net.onelitefeather.ducula.client.render.slice.CuboidRender;
import net.onelitefeather.ducula.client.render.slice.PointRender;
import net.onelitefeather.ducula.client.render.slice.PolygonRender;
import net.onelitefeather.ducula.client.render.slice.ShapeRender;
import net.onelitefeather.ducula.client.service.RegionStoreService;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.shape.CuboidShape;
import net.onelitefeather.ducula.region.shape.PointShape;
import net.onelitefeather.ducula.region.shape.PolygonShape;
import net.onelitefeather.ducula.region.shape.Shape;
import net.onelitefeather.ducula.region.type.RegionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class RegionRendererTest {

    private RegionStoreService regionStore;
    private RegionRenderer regionRenderer;

    @BeforeEach
    void setUp() {
        regionStore = new RegionStoreService();
        regionRenderer = new RegionRenderer(regionStore);
    }

    @Test
    void testDefaultSlicesRegistered() {
        assertNotNull(regionRenderer.getSlice(CuboidShape.class));
        assertInstanceOf(CuboidRender.class, regionRenderer.getSlice(CuboidShape.class));

        assertNotNull(regionRenderer.getSlice(PolygonShape.class));
        assertInstanceOf(PolygonRender.class, regionRenderer.getSlice(PolygonShape.class));

        assertNotNull(regionRenderer.getSlice(PointShape.class));
        assertInstanceOf(PointRender.class, regionRenderer.getSlice(PointShape.class));
    }

    @Test
    void testRegisterAndUnregisterCustomSlice() {
        record DummyShape() implements Shape {
            @Override
            public int compareTo(Shape o) { return 0; }
            @Override
            public boolean intersect2D(Vec3i position) { return false; }
            @Override
            public boolean intersect3D(Vec3i position) { return false; }
        }

        ShapeRender<DummyShape> dummySlice = new ShapeRender<>() {
            @Override
            public void renderOutline(PoseStack.Pose pose, VertexConsumer consumer, Region region, DummyShape shape) {}
            @Override
            public void renderFaces(PoseStack.Pose pose, VertexConsumer consumer, Region region, DummyShape shape) {}
        };

        assertNull(regionRenderer.getSlice(DummyShape.class));

        regionRenderer.registerSlice(DummyShape.class, dummySlice);
        assertEquals(dummySlice, regionRenderer.getSlice(DummyShape.class));

        regionRenderer.unregisterSlice(DummyShape.class);
        assertNull(regionRenderer.getSlice(DummyShape.class));
    }

    @Test
    void testDelegationToSlice() {
        AtomicBoolean outlineCalled = new AtomicBoolean(false);
        AtomicBoolean facesCalled = new AtomicBoolean(false);

        ShapeRender<CuboidShape> mockSlice = new ShapeRender<>() {
            @Override
            public void renderOutline(PoseStack.Pose pose, VertexConsumer consumer, Region region, CuboidShape shape) {
                outlineCalled.set(true);
            }

            @Override
            public void renderFaces(PoseStack.Pose pose, VertexConsumer consumer, Region region, CuboidShape shape) {
                facesCalled.set(true);
            }
        };

        regionRenderer.registerSlice(CuboidShape.class, mockSlice);

        Region cuboidRegion = Region.builder(RegionType.CUBOID)
                .id(UUID.randomUUID())
                .color(Color.RED)
                .shape(new CuboidShape(new Vec3i(0, 0, 0), new Vec3i(5, 5, 5), 5))
                .build();

        PoseStack poseStack = new PoseStack();
        PoseStack.Pose pose = poseStack.last();
        RecordingVertexConsumer consumer = new RecordingVertexConsumer();

        regionRenderer.renderRegionOutline(pose, consumer, cuboidRegion);
        assertTrue(outlineCalled.get());

        regionRenderer.renderRegionFaces(pose, consumer, cuboidRegion);
        assertTrue(facesCalled.get());
    }

    @Test
    void testPolygonRenderSliceGeneratesVertices() {
        PolygonShape polygon = new PolygonShape(List.of(
                new Vec3i(0, 64, 0),
                new Vec3i(10, 64, 0),
                new Vec3i(10, 64, 10),
                new Vec3i(0, 64, 10)
        ), 64.0, 65.0);

        Region region = Region.builder(RegionType.POLYGON)
                .id(UUID.randomUUID())
                .color(Color.GREEN)
                .shape(polygon)
                .build();

        PoseStack poseStack = new PoseStack();
        PoseStack.Pose pose = poseStack.last();

        RecordingVertexConsumer lineConsumer = new RecordingVertexConsumer();
        regionRenderer.renderRegionOutline(pose, lineConsumer, region);
        assertTrue(lineConsumer.vertexCount > 0);
        assertTrue(lineConsumer.lineWidthSetCount > 0, "Line width must be set on outline vertices");

        RecordingVertexConsumer faceConsumer = new RecordingVertexConsumer();
        regionRenderer.renderRegionFaces(pose, faceConsumer, region);
        assertTrue(faceConsumer.vertexCount > 0);
    }

    @Test
    void testCuboidRenderSliceGeneratesVertices() {
        CuboidShape cuboid = new CuboidShape(new Vec3i(0, 0, 0), new Vec3i(2, 2, 2), 2);
        Region region = Region.builder(RegionType.CUBOID)
                .id(UUID.randomUUID())
                .color(Color.BLUE)
                .shape(cuboid)
                .build();

        PoseStack poseStack = new PoseStack();
        PoseStack.Pose pose = poseStack.last();

        RecordingVertexConsumer lineConsumer = new RecordingVertexConsumer();
        regionRenderer.renderRegionOutline(pose, lineConsumer, region);
        assertTrue(lineConsumer.vertexCount > 24, "Cuboid wireframe with corner markers should have > 24 vertices");
        assertEquals(lineConsumer.vertexCount, lineConsumer.lineWidthSetCount);

        RecordingVertexConsumer faceConsumer = new RecordingVertexConsumer();
        regionRenderer.renderRegionFaces(pose, faceConsumer, region);
        assertTrue(faceConsumer.vertexCount > 24, "Cuboid faces with corner markers should have > 24 vertices");
    }

    @Test
    void testPointRenderSliceGeneratesVertices() {
        PointShape point = new PointShape(new Vec3i(5, 64, 5));
        Region region = Region.builder(RegionType.POINT)
                .id(UUID.randomUUID())
                .color(Color.YELLOW)
                .shape(point)
                .build();

        PoseStack poseStack = new PoseStack();
        PoseStack.Pose pose = poseStack.last();

        RecordingVertexConsumer lineConsumer = new RecordingVertexConsumer();
        regionRenderer.renderRegionOutline(pose, lineConsumer, region);
        assertEquals(24, lineConsumer.vertexCount);

        RecordingVertexConsumer faceConsumer = new RecordingVertexConsumer();
        regionRenderer.renderRegionFaces(pose, faceConsumer, region);
        assertEquals(24, faceConsumer.vertexCount);
    }

    private static class RecordingVertexConsumer implements VertexConsumer {
        int vertexCount = 0;
        int lineWidthSetCount = 0;

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            vertexCount++;
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            lineWidthSetCount++;
            return this;
        }
    }
}

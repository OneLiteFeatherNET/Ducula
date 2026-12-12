package net.onelitefeather.ducula.client.render.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Vec3i;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.RegionFlags;
import net.onelitefeather.ducula.region.shape.CuboidShape;
import net.onelitefeather.ducula.region.type.RegionType;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CuboidRenderTest {

    private final CuboidRender render = new CuboidRender();

    @Test
    void singleBlockIsDrawnWithoutCornerMarkers() {
        Region region = cuboid(new Vec3i(3, 64, 5), new Vec3i(3, 64, 5));

        // Twelve edges with two vertices each and six faces with four vertices each
        assertEquals(24, outline(region).size());
        assertEquals(24, faces(region).size());
    }

    @Test
    void singleBlockIsSlightlyLargerThanTheBlock() {
        List<float[]> vertices = outline(cuboid(new Vec3i(3, 64, 5), new Vec3i(3, 64, 5)));

        assertTrue(vertices.stream().anyMatch(vertex -> vertex[0] < 3 && vertex[1] < 64 && vertex[2] < 5));
        assertTrue(vertices.stream().anyMatch(vertex -> vertex[0] > 4 && vertex[1] > 65 && vertex[2] > 6));
    }

    @Test
    void largerCuboidKeepsItsCornerMarkers() {
        Region region = cuboid(new Vec3i(0, 64, 0), new Vec3i(0, 65, 0));

        assertTrue(outline(region).size() > 24);
        assertTrue(faces(region).size() > 24);
    }

    @Test
    void singleBlockWithWallsOnlyHasNoBottomAndTopFace() {
        Region region = cuboid(new Vec3i(3, 64, 5), new Vec3i(3, 64, 5), RegionFlags.WALLS_ONLY);

        // Four side walls with four vertices each
        assertEquals(16, faces(region).size());
    }

    @Test
    void largerCuboidWithWallsOnlyLeavesOutTwoFaces() {
        Region filled = cuboid(new Vec3i(0, 64, 0), new Vec3i(0, 65, 0));
        Region wallsOnly = cuboid(new Vec3i(0, 64, 0), new Vec3i(0, 65, 0), RegionFlags.WALLS_ONLY);

        assertEquals(faces(filled).size() - 8, faces(wallsOnly).size());
    }

    @Test
    void highlightKeepsTheShapeOfTheCuboid() {
        Region normal = cuboid(new Vec3i(0, 64, 0), new Vec3i(0, 65, 0));
        Region highlighted = cuboid(new Vec3i(0, 64, 0), new Vec3i(0, 65, 0), RegionFlags.HIGHLIGHT);

        assertEquals(outline(normal).size(), outline(highlighted).size());
        assertEquals(faces(normal).size(), faces(highlighted).size());
    }

    private List<float[]> outline(Region region) {
        Recorder recorder = new Recorder();
        render.renderOutline(new PoseStack().last(), recorder, region, (CuboidShape) region.shape());
        return recorder.vertices;
    }

    private List<float[]> faces(Region region) {
        Recorder recorder = new Recorder();
        render.renderFaces(new PoseStack().last(), recorder, region, (CuboidShape) region.shape());
        return recorder.vertices;
    }

    private static Region cuboid(Vec3i lower, Vec3i upper) {
        return cuboid(lower, upper, (byte) 0);
    }

    private static Region cuboid(Vec3i lower, Vec3i upper, byte flags) {
        return Region.builder(RegionType.CUBOID)
                .id(UUID.randomUUID())
                .color(new Color(0xFF3399FF, true))
                .shape(new CuboidShape(lower, upper, 0))
                .flags(flags)
                .build();
    }

    // Records the position of every vertex
    private static final class Recorder implements VertexConsumer {

        private final List<float[]> vertices = new ArrayList<>();

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            vertices.add(new float[]{x, y, z});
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
            return this;
        }
    }
}

package net.onelitefeather.ducula.client.render.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Vec3i;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.shape.CustomShape;
import net.onelitefeather.ducula.region.type.RegionType;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomRenderTest {

    private static final float EPSILON = 0.001f;

    private final CustomRender render = new CustomRender();

    @Test
    void outlineRunsOnTopOfTheBlocks() {
        List<float[]> vertices = outline(path(0xFF3399FF, new Vec3i(0, 64, 0), new Vec3i(5, 64, 0), new Vec3i(5, 64, 3)));

        // Slightly above the top face, so the line isn't hidden inside the clicked blocks
        float top = 65 + CustomRender.SURFACE_OFFSET;
        assertEquals(4, vertices.size());
        assertVertex(vertices.get(0), 0.5f, top, 0.5f);
        assertVertex(vertices.get(1), 5.5f, top, 0.5f);
        assertVertex(vertices.get(2), 5.5f, top, 0.5f);
        assertVertex(vertices.get(3), 5.5f, top, 3.5f);
        assertTrue(CustomRender.SURFACE_OFFSET > 0);
    }

    @Test
    void outlineDoesNotCloseThePath() {
        List<float[]> vertices = outline(path(0xFF3399FF, new Vec3i(0, 64, 0), new Vec3i(5, 64, 0), new Vec3i(5, 64, 3)));

        assertTrue(vertices.stream().noneMatch(vertex -> vertex[2] > 3 && vertex[0] < 1),
                "There should be no line back to the first point");
    }

    @Test
    void outlineKeepsTheTransparencyOfTheRegion() {
        List<float[]> vertices = outline(path(0x553399FF, new Vec3i(0, 64, 0), new Vec3i(5, 64, 0)));

        assertTrue(vertices.stream().allMatch(vertex -> vertex[3] == 0x55));
    }

    @Test
    void facesAreEmpty() {
        Recorder recorder = new Recorder();
        Region region = path(0xFF3399FF, new Vec3i(0, 64, 0), new Vec3i(5, 64, 0));
        render.renderFaces(new PoseStack().last(), recorder, region, (CustomShape) region.shape());

        assertEquals(0, recorder.vertices.size());
    }

    private List<float[]> outline(Region region) {
        Recorder recorder = new Recorder();
        render.renderOutline(new PoseStack().last(), recorder, region, (CustomShape) region.shape());
        return recorder.vertices;
    }

    private static Region path(int argb, Vec3i... points) {
        return Region.builder(RegionType.CUSTOM)
                .id(UUID.randomUUID())
                .color(new Color(argb, true))
                .shape(new CustomShape(List.of(points)))
                .build();
    }

    private static void assertVertex(float[] vertex, float x, float y, float z) {
        assertEquals(x, vertex[0], EPSILON);
        assertEquals(y, vertex[1], EPSILON);
        assertEquals(z, vertex[2], EPSILON);
    }

    // Records x, y, z and alpha of every vertex
    private static final class Recorder implements VertexConsumer {

        private final List<float[]> vertices = new ArrayList<>();

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            vertices.add(new float[]{x, y, z, 0});
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            vertices.getLast()[3] = alpha;
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            return setColor((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, (color >>> 24) & 0xFF);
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

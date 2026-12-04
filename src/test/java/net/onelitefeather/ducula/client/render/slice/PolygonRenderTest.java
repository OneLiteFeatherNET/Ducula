package net.onelitefeather.ducula.client.render.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Vec3i;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.RegionFlags;
import net.onelitefeather.ducula.region.shape.PointShape;
import net.onelitefeather.ducula.region.shape.PolygonShape;
import net.onelitefeather.ducula.region.type.RegionType;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PolygonRenderTest {

    private static final float EPSILON = 0.01f;
    private static final List<Vec3i> CORNERS = List.of(
            new Vec3i(0, 64, 0),
            new Vec3i(10, 64, 0),
            new Vec3i(10, 64, 10),
            new Vec3i(0, 64, 10)
    );

    private final PolygonRender render = new PolygonRender();
    private final Region region = Region.builder(RegionType.POLYGON)
            .id(UUID.randomUUID())
            .color(new Color(0x33, 0xCC, 0x33, 0xFF))
            .shape(new PolygonShape(CORNERS, 64, 67))
            .build();

    @Test
    void geometryIsComputedOncePerShape() {
        PolygonShape shape = (PolygonShape) region.shape();

        assertSame(render.geometry(shape), render.geometry(shape));
    }

    @Test
    void outlineMarksTheBlockOfEveryCorner() {
        List<Vertex> markers = markerVertices();

        for (Vec3i corner : CORNERS) {
            assertTrue(containsNear(markers, corner.getX(), 64, corner.getZ()),
                    "Missing lower marker corner at " + corner);
            assertTrue(containsNear(markers, corner.getX() + 1, 65, corner.getZ() + 1),
                    "Missing upper marker corner at " + corner);
        }
    }

    @Test
    void outlineMarksTheCornersOnlyAtTheBottom() {
        List<Vertex> markers = markerVertices();

        assertEquals(CORNERS.size() * 24, markers.size());
        assertFalse(markers.stream().anyMatch(vertex -> vertex.y() > 65 + EPSILON));
    }

    @Test
    void markerColorStandsOutFromTheRegion() {
        Vertex marker = markerVertices().getFirst();
        Vertex edge = outlineVertices().stream()
                .filter(vertex -> vertex.lineWidth() != AbstractShapeRender.CORNER_LINE_WIDTH)
                .findFirst()
                .orElseThrow();

        assertEquals(255, marker.alpha());
        assertNotEquals(edge.color(), marker.color());
        assertTrue(marker.red() > 0x33 && marker.blue() > 0x33, "Marker should be brighter than the region");
    }

    @Test
    void outlineCoversTheCornerBlocksAndTheTopLayer() {
        List<Vertex> edges = outlineVertices().stream()
                .filter(vertex -> vertex.lineWidth() != AbstractShapeRender.CORNER_LINE_WIDTH)
                .toList();

        assertTrue(containsNear(edges, 11, 64, 11), "Wall should end behind the far corner block");
        assertTrue(containsNear(edges, 11, 68, 11), "Wall should end above the top block layer");
        assertFalse(containsNear(edges, 10, 64, 10), "Wall should not end inside the far corner block");
    }

    @Test
    void facesContainNoCornerMarkers() {
        RecordingConsumer consumer = new RecordingConsumer();
        render.renderFaces(new PoseStack().last(), consumer, region, (PolygonShape) region.shape());

        // Four side walls with four vertices each and two caps of two triangles with eight vertices each
        assertEquals(4 * 4 + 2 * 8, consumer.vertices.size());
    }

    @Test
    void wallsOnlyLeavesOutTheBottomAndTopFaces() {
        Region wallsOnly = Region.builder(RegionType.POLYGON)
                .id(UUID.randomUUID())
                .color(new Color(0x33, 0xCC, 0x33, 0xFF))
                .shape(new PolygonShape(CORNERS, 64, 67))
                .flags(RegionFlags.WALLS_ONLY)
                .build();
        RecordingConsumer consumer = new RecordingConsumer();
        render.renderFaces(new PoseStack().last(), consumer, wallsOnly, (PolygonShape) wallsOnly.shape());

        // Only the four side walls with four vertices each
        assertEquals(4 * 4, consumer.vertices.size());
    }

    @Test
    void wallsOnlyDrawsLighterWalls() {
        Region wallsOnly = Region.builder(RegionType.POLYGON)
                .id(UUID.randomUUID())
                .color(new Color(0x33, 0xCC, 0x33, 0xFF))
                .shape(new PolygonShape(CORNERS, 64, 67))
                .flags(RegionFlags.WALLS_ONLY)
                .build();
        RecordingConsumer filled = new RecordingConsumer();
        RecordingConsumer walls = new RecordingConsumer();
        render.renderFaces(new PoseStack().last(), filled, region, (PolygonShape) region.shape());
        render.renderFaces(new PoseStack().last(), walls, wallsOnly, (PolygonShape) wallsOnly.shape());

        assertTrue(walls.vertices.getFirst().alpha() > 0, "Walls should stay visible");
        assertTrue(walls.vertices.getFirst().alpha() < filled.vertices.getFirst().alpha(), "Walls should be lighter");
    }

    @Test
    void outlineIsTheSameWithWallsOnly() {
        Region wallsOnly = Region.builder(RegionType.POLYGON)
                .id(UUID.randomUUID())
                .color(new Color(0x33, 0xCC, 0x33, 0xFF))
                .shape(new PolygonShape(CORNERS, 64, 67))
                .flags(RegionFlags.WALLS_ONLY)
                .build();
        RecordingConsumer consumer = new RecordingConsumer();
        render.renderOutline(new PoseStack().last(), consumer, wallsOnly, (PolygonShape) wallsOnly.shape());

        assertEquals(outlineVertices().size(), consumer.vertices.size());
    }

    @Test
    void highlightDrawsThickerAndOpaqueEdges() {
        Region highlighted = polygon((byte) (RegionFlags.WALLS_ONLY | RegionFlags.HIGHLIGHT));
        RecordingConsumer consumer = new RecordingConsumer();
        render.renderOutline(new PoseStack().last(), consumer, highlighted, (PolygonShape) highlighted.shape());

        Vertex edge = consumer.vertices.stream()
                .filter(vertex -> vertex.lineWidth() != AbstractShapeRender.CORNER_LINE_WIDTH)
                .findFirst()
                .orElseThrow();
        assertEquals(AbstractShapeRender.HIGHLIGHT_LINE_WIDTH, edge.lineWidth());
        assertEquals(255, edge.alpha());
    }

    @Test
    void highlightDrawsStrongerWalls() {
        Region walls = polygon(RegionFlags.WALLS_ONLY);
        Region highlighted = polygon((byte) (RegionFlags.WALLS_ONLY | RegionFlags.HIGHLIGHT));
        RecordingConsumer normal = new RecordingConsumer();
        RecordingConsumer strong = new RecordingConsumer();
        render.renderFaces(new PoseStack().last(), normal, walls, (PolygonShape) walls.shape());
        render.renderFaces(new PoseStack().last(), strong, highlighted, (PolygonShape) highlighted.shape());

        assertEquals(normal.vertices.size(), strong.vertices.size(), "Highlight should keep the walls only");
        assertTrue(strong.vertices.getFirst().alpha() > normal.vertices.getFirst().alpha());
    }

    @Test
    void highlightFadesInAfterItWasSet() {
        Region region = fadingPolygon(RegionFlags.HIGHLIGHT, 1000);

        assertEquals(0.0f, AbstractShapeRender.highlightProgress(region, 1000), EPSILON);
        assertEquals(0.5f, AbstractShapeRender.highlightProgress(region, 1000 + AbstractShapeRender.HIGHLIGHT_FADE_MILLIS / 2), EPSILON);
        assertEquals(1.0f, AbstractShapeRender.highlightProgress(region, 1000 + AbstractShapeRender.HIGHLIGHT_FADE_MILLIS * 2), EPSILON);
    }

    @Test
    void highlightFadesOutAfterItWasRemoved() {
        Region region = fadingPolygon((byte) 0, 1000);

        assertEquals(1.0f, AbstractShapeRender.highlightProgress(region, 1000), EPSILON);
        assertEquals(0.0f, AbstractShapeRender.highlightProgress(region, 1000 + AbstractShapeRender.HIGHLIGHT_FADE_MILLIS), EPSILON);
    }

    @Test
    void highlightOfTheParentCountsAsHighlight() {
        Region child = Region.builder(RegionType.POINT)
                .id(UUID.randomUUID())
                .color(Color.MAGENTA)
                .shape(new PointShape(new Vec3i(2, 64, 3)))
                .parentHighlighted(true)
                .build();

        assertEquals(1.0f, AbstractShapeRender.highlightProgress(child, 1000), EPSILON);
    }

    @Test
    void highlightWithoutChangeIsShownAtOnce() {
        assertEquals(1.0f, AbstractShapeRender.highlightProgress(polygon(RegionFlags.HIGHLIGHT), 1000), EPSILON);
        assertEquals(0.0f, AbstractShapeRender.highlightProgress(polygon((byte) 0), 1000), EPSILON);
    }

    private static Region fadingPolygon(byte flags, long highlightChangedAt) {
        return Region.builder(RegionType.POLYGON)
                .id(UUID.randomUUID())
                .color(new Color(0x33, 0xCC, 0x33, 0xFF))
                .shape(new PolygonShape(CORNERS, 64, 67))
                .flags(flags)
                .highlightChangedAt(highlightChangedAt)
                .build();
    }

    private static Region polygon(byte flags) {
        return Region.builder(RegionType.POLYGON)
                .id(UUID.randomUUID())
                .color(new Color(0x33, 0xCC, 0x33, 0xFF))
                .shape(new PolygonShape(CORNERS, 64, 67))
                .flags(flags)
                .build();
    }

    private List<Vertex> outlineVertices() {
        RecordingConsumer consumer = new RecordingConsumer();
        render.renderOutline(new PoseStack().last(), consumer, region, (PolygonShape) region.shape());
        return consumer.vertices;
    }

    private List<Vertex> markerVertices() {
        return outlineVertices().stream()
                .filter(vertex -> vertex.lineWidth() == AbstractShapeRender.CORNER_LINE_WIDTH)
                .toList();
    }

    private static boolean containsNear(List<Vertex> vertices, float x, float y, float z) {
        return vertices.stream().anyMatch(vertex -> Math.abs(vertex.x() - x) < EPSILON
                && Math.abs(vertex.y() - y) < EPSILON
                && Math.abs(vertex.z() - z) < EPSILON);
    }

    private record Vertex(float x, float y, float z, int red, int green, int blue, int alpha, float lineWidth) {

        int color() {
            return (alpha << 24) | (red << 16) | (green << 8) | blue;
        }
    }

    private static final class RecordingConsumer implements VertexConsumer {

        private final List<Vertex> vertices = new ArrayList<>();

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            vertices.add(new Vertex(x, y, z, 0, 0, 0, 0, 0));
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            Vertex last = vertices.removeLast();
            vertices.add(new Vertex(last.x(), last.y(), last.z(), red, green, blue, alpha, last.lineWidth()));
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
        public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            Vertex last = vertices.removeLast();
            vertices.add(new Vertex(last.x(), last.y(), last.z(), last.red(), last.green(), last.blue(), last.alpha(), width));
            return this;
        }
    }
}

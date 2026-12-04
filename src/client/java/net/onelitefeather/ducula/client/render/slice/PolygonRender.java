package net.onelitefeather.ducula.client.render.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Vec3i;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.shape.PolygonShape;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Render slice responsible for rendering {@link PolygonShape} regions.
 *
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
public class PolygonRender extends AbstractShapeRender<PolygonShape> {

    // Computed once per shape instead of every frame, an entry is dropped when its shape is no longer used
    private final Map<PolygonShape, PolygonGeometry> geometries = Collections.synchronizedMap(new WeakHashMap<>());

    PolygonGeometry geometry(PolygonShape polygon) {
        return this.geometries.computeIfAbsent(polygon, shape -> PolygonGeometry.of(shape.vertices()));
    }

    @Override
    public void renderOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            PolygonShape polygon
    ) {
        List<Vec3i> vertices = polygon.vertices();
        int n = vertices.size();
        if (n < 2) {
            return;
        }

        Color color = getOutlineColor(region);
        float lineWidth = getLineWidth(region);
        Color markerColor = getMarkerColor(region);
        int markerY = (int) Math.floor(polygon.yMin());
        float y1 = (float) polygon.yMin();
        float y2 = (float) polygon.yMax() + 1;
        PolygonGeometry geometry = geometry(polygon);
        List<PolygonFootprint.Point> outline = geometry.outline();

        for (int i = 0; i < n; i++) {
            PolygonFootprint.Point p1 = outline.get(i);
            PolygonFootprint.Point p2 = outline.get((i + 1) % n);

            // Bottom edge, top edge, vertical pillar
            renderLine(pose, consumer, p1.x(), y1, p1.z(), p2.x(), y1, p2.z(), color, lineWidth);
            renderLine(pose, consumer, p1.x(), y2, p1.z(), p2.x(), y2, p2.z(), color, lineWidth);
            renderLine(pose, consumer, p1.x(), y1, p1.z(), p1.x(), y2, p1.z(), color, lineWidth);

            // Marks the block of the corner, only at the bottom where it was set
            Vec3i corner = vertices.get(i);
            renderBlockMarkerOutline(pose, consumer, corner.getX(), markerY, corner.getZ(), markerColor);
        }
    }

    @Override
    public void renderFaces(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            PolygonShape polygon
    ) {
        List<Vec3i> vertices = polygon.vertices();
        int n = vertices.size();
        if (n < 3) {
            return;
        }

        Color color = getFaceColor(region);
        Matrix4f matrix = pose.pose();
        float y1 = (float) polygon.yMin();
        float y2 = (float) polygon.yMax() + 1;
        PolygonGeometry geometry = geometry(polygon);
        List<PolygonFootprint.Point> outline = geometry.outline();

        // Side walls (quads for each perimeter edge)
        for (int i = 0; i < n; i++) {
            PolygonFootprint.Point p1 = outline.get(i);
            PolygonFootprint.Point p2 = outline.get((i + 1) % n);
            renderQuad(consumer, matrix, p1.x(), y1, p1.z(), p2.x(), y1, p2.z(), p2.x(), y2, p2.z(), p1.x(), y2, p1.z(), color);
        }

        if (isWallsOnly(region)) {
            return;
        }

        // Bottom & Top faces, triangulated so concave polygons are filled correctly
        renderPolygonCaps(consumer, matrix, outline, geometry.triangles(), y1, y2, color);
    }

    private void renderPolygonCaps(
            VertexConsumer consumer,
            Matrix4f matrix,
            List<PolygonFootprint.Point> outline,
            List<int[]> triangles,
            float y1,
            float y2,
            Color color
    ) {
        int r = color.getRed(), g = color.getGreen(), b = color.getBlue(), a = color.getAlpha();

        for (int[] triangle : triangles) {
            PolygonFootprint.Point v0 = outline.get(triangle[0]);
            PolygonFootprint.Point v1 = outline.get(triangle[1]);
            PolygonFootprint.Point v2 = outline.get(triangle[2]);

            // Bottom triangle
            consumer.addVertex(matrix, v0.x(), y1, v0.z()).setColor(r, g, b, a);
            consumer.addVertex(matrix, v1.x(), y1, v1.z()).setColor(r, g, b, a);
            consumer.addVertex(matrix, v2.x(), y1, v2.z()).setColor(r, g, b, a);
            consumer.addVertex(matrix, v0.x(), y1, v0.z()).setColor(r, g, b, a);

            // Top triangle
            consumer.addVertex(matrix, v0.x(), y2, v0.z()).setColor(r, g, b, a);
            consumer.addVertex(matrix, v2.x(), y2, v2.z()).setColor(r, g, b, a);
            consumer.addVertex(matrix, v1.x(), y2, v1.z()).setColor(r, g, b, a);
            consumer.addVertex(matrix, v0.x(), y2, v0.z()).setColor(r, g, b, a);
        }
    }
}

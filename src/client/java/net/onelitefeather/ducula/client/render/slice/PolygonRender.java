package net.onelitefeather.ducula.client.render.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Vec3i;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.shape.PolygonShape;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.List;

/**
 * Render slice responsible for rendering {@link PolygonShape} regions.
 *
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
public class PolygonRender extends AbstractShapeRender<PolygonShape> {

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
        float y1 = (float) polygon.yMin();
        float y2 = (float) polygon.yMax();

        for (int i = 0; i < n; i++) {
            Vec3i v1 = vertices.get(i);
            Vec3i v2 = vertices.get((i + 1) % n);

            float x1 = v1.getX(), z1 = v1.getZ();
            float x2 = v2.getX(), z2 = v2.getZ();

            // Bottom edge, top edge, vertical pillar
            renderLine(pose, consumer, x1, y1, z1, x2, y1, z2, color);
            renderLine(pose, consumer, x1, y2, z1, x2, y2, z2, color);
            renderLine(pose, consumer, x1, y1, z1, x1, y2, z1, color);

            // 3D Corner marker cubes at bottom and top vertex
            renderCornerMarkerOutline(pose, consumer, x1, y1, z1, color);
            renderCornerMarkerOutline(pose, consumer, x1, y2, z1, color);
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
        float y2 = (float) polygon.yMax();

        // Side walls (quads for each perimeter edge)
        for (int i = 0; i < n; i++) {
            Vec3i v1 = vertices.get(i);
            Vec3i v2 = vertices.get((i + 1) % n);

            float x1 = v1.getX(), z1 = v1.getZ();
            float x2 = v2.getX(), z2 = v2.getZ();

            renderQuad(consumer, matrix, x1, y1, z1, x2, y1, z2, x2, y2, z2, x1, y2, z1, color);

            // 3D Corner marker cube faces at bottom and top vertex
            renderCornerMarkerFaces(consumer, matrix, x1, y1, z1, color);
            renderCornerMarkerFaces(consumer, matrix, x1, y2, z1, color);
        }

        // Bottom & Top faces (triangulation via fan from first vertex)
        renderPolygonCaps(consumer, matrix, vertices, y1, y2, color);
    }

    private void renderPolygonCaps(
            VertexConsumer consumer,
            Matrix4f matrix,
            List<Vec3i> vertices,
            float y1,
            float y2,
            Color color
    ) {
        int r = color.getRed(), g = color.getGreen(), b = color.getBlue(), a = color.getAlpha();
        Vec3i v0 = vertices.get(0);
        float x0 = v0.getX(), z0 = v0.getZ();
        int n = vertices.size();

        for (int i = 1; i < n - 1; i++) {
            Vec3i v1 = vertices.get(i);
            Vec3i v2 = vertices.get(i + 1);

            // Bottom triangle
            consumer.addVertex(matrix, x0, y1, z0).setColor(r, g, b, a);
            consumer.addVertex(matrix, (float) v1.getX(), y1, (float) v1.getZ()).setColor(r, g, b, a);
            consumer.addVertex(matrix, (float) v2.getX(), y1, (float) v2.getZ()).setColor(r, g, b, a);
            consumer.addVertex(matrix, x0, y1, z0).setColor(r, g, b, a);

            // Top triangle
            consumer.addVertex(matrix, x0, y2, z0).setColor(r, g, b, a);
            consumer.addVertex(matrix, (float) v2.getX(), y2, (float) v2.getZ()).setColor(r, g, b, a);
            consumer.addVertex(matrix, (float) v1.getX(), y2, (float) v1.getZ()).setColor(r, g, b, a);
            consumer.addVertex(matrix, x0, y2, z0).setColor(r, g, b, a);
        }
    }
}

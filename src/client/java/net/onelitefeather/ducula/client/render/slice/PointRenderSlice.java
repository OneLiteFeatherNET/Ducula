package net.onelitefeather.ducula.client.render.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Vec3i;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.shape.PointShape;
import org.joml.Matrix4f;

/**
 * Render slice responsible for rendering {@link PointShape} regions (markers).
 *
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
public class PointRenderSlice extends AbstractShapeRenderSlice<PointShape> {

    private static final float OFFSET_MIN = 0.35f;
    private static final float OFFSET_MAX = 0.65f;

    @Override
    public void renderOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            PointShape point
    ) {
        float[] c = getOutlineColorComponents(region);
        float r = c[0], g = c[1], b = c[2], a = c[3];

        Vec3i pos = point.position();
        float minX = pos.getX() + OFFSET_MIN;
        float minY = pos.getY() + OFFSET_MIN;
        float minZ = pos.getZ() + OFFSET_MIN;
        float maxX = pos.getX() + OFFSET_MAX;
        float maxY = pos.getY() + OFFSET_MAX;
        float maxZ = pos.getZ() + OFFSET_MAX;

        // Bottom rectangle
        renderLine(pose, consumer, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
        renderLine(pose, consumer, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
        renderLine(pose, consumer, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);
        renderLine(pose, consumer, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);

        // Top rectangle
        renderLine(pose, consumer, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
        renderLine(pose, consumer, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
        renderLine(pose, consumer, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
        renderLine(pose, consumer, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);

        // Vertical pillars
        renderLine(pose, consumer, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
        renderLine(pose, consumer, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
        renderLine(pose, consumer, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
        renderLine(pose, consumer, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);
    }

    @Override
    public void renderFaces(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            PointShape point
    ) {
        float[] c = getFaceColorComponents(region);
        float r = c[0], g = c[1], b = c[2], a = c[3];

        Vec3i pos = point.position();
        float minX = pos.getX() + OFFSET_MIN;
        float minY = pos.getY() + OFFSET_MIN;
        float minZ = pos.getZ() + OFFSET_MIN;
        float maxX = pos.getX() + OFFSET_MAX;
        float maxY = pos.getY() + OFFSET_MAX;
        float maxZ = pos.getZ() + OFFSET_MAX;

        Matrix4f matrix = pose.pose();

        // Bottom face (y1)
        renderQuad(consumer, matrix, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);

        // Top face (y2)
        renderQuad(consumer, matrix, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, minX, maxY, minZ, r, g, b, a);

        // North face (z1)
        renderQuad(consumer, matrix, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ, r, g, b, a);

        // South face (z2)
        renderQuad(consumer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, minX, minY, maxZ, r, g, b, a);

        // West face (x1)
        renderQuad(consumer, matrix, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, minX, minY, minZ, r, g, b, a);

        // East face (x2)
        renderQuad(consumer, matrix, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, r, g, b, a);
    }
}

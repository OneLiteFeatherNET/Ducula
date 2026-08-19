package net.onelitefeather.ducula.client.render.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Vec3i;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.shape.CuboidShape;
import org.joml.Matrix4f;

/**
 * Render slice responsible for rendering {@link CuboidShape} regions.
 *
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
public class CuboidRenderSlice extends AbstractShapeRenderSlice<CuboidShape> {

    @Override
    public void renderOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            CuboidShape cuboid
    ) {
        float[] c = getOutlineColorComponents(region);
        float r = c[0], g = c[1], b = c[2], a = c[3];

        Vec3i lower = cuboid.lower();
        Vec3i upper = cuboid.upper();

        float minX = Math.min(lower.getX(), upper.getX());
        float minY = Math.min(lower.getY(), upper.getY());
        float minZ = Math.min(lower.getZ(), upper.getZ());
        float maxX = Math.max(lower.getX(), upper.getX()) + 1.0f;
        float maxY = Math.max(lower.getY(), upper.getY()) + 1.0f;
        float maxZ = Math.max(lower.getZ(), upper.getZ()) + 1.0f;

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
            CuboidShape cuboid
    ) {
        float[] c = getFaceColorComponents(region);
        float r = c[0], g = c[1], b = c[2], a = c[3];

        Vec3i lower = cuboid.lower();
        Vec3i upper = cuboid.upper();

        float minX = Math.min(lower.getX(), upper.getX());
        float minY = Math.min(lower.getY(), upper.getY());
        float minZ = Math.min(lower.getZ(), upper.getZ());
        float maxX = Math.max(lower.getX(), upper.getX()) + 1.0f;
        float maxY = Math.max(lower.getY(), upper.getY()) + 1.0f;
        float maxZ = Math.max(lower.getZ(), upper.getZ()) + 1.0f;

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

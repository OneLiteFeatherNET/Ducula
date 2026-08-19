package net.onelitefeather.ducula.client.render.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Vec3i;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.shape.CuboidShape;
import org.joml.Matrix4f;

import java.awt.Color;

/**
 * Render slice responsible for rendering {@link CuboidShape} regions.
 *
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
public class CuboidRender extends AbstractShapeRender<CuboidShape> {

    @Override
    public void renderOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            CuboidShape cuboid
    ) {
        Vec3i lower = cuboid.lower();
        Vec3i upper = cuboid.upper();

        float minX = Math.min(lower.getX(), upper.getX());
        float minY = Math.min(lower.getY(), upper.getY());
        float minZ = Math.min(lower.getZ(), upper.getZ());
        float maxX = Math.max(lower.getX(), upper.getX()) + 1.0f;
        float maxY = Math.max(lower.getY(), upper.getY()) + 1.0f;
        float maxZ = Math.max(lower.getZ(), upper.getZ()) + 1.0f;

        Color color = getOutlineColor(region);

        // Main bounding box
        renderBoxOutline(pose, consumer, minX, minY, minZ, maxX, maxY, maxZ, color);

        // 8 Corner marker cubes
        renderCornerMarkerOutline(pose, consumer, minX, minY, minZ, color);
        renderCornerMarkerOutline(pose, consumer, maxX, minY, minZ, color);
        renderCornerMarkerOutline(pose, consumer, minX, minY, maxZ, color);
        renderCornerMarkerOutline(pose, consumer, maxX, minY, maxZ, color);

        renderCornerMarkerOutline(pose, consumer, minX, maxY, minZ, color);
        renderCornerMarkerOutline(pose, consumer, maxX, maxY, minZ, color);
        renderCornerMarkerOutline(pose, consumer, minX, maxY, maxZ, color);
        renderCornerMarkerOutline(pose, consumer, maxX, maxY, maxZ, color);
    }

    @Override
    public void renderFaces(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            CuboidShape cuboid
    ) {
        Vec3i lower = cuboid.lower();
        Vec3i upper = cuboid.upper();

        float minX = Math.min(lower.getX(), upper.getX());
        float minY = Math.min(lower.getY(), upper.getY());
        float minZ = Math.min(lower.getZ(), upper.getZ());
        float maxX = Math.max(lower.getX(), upper.getX()) + 1.0f;
        float maxY = Math.max(lower.getY(), upper.getY()) + 1.0f;
        float maxZ = Math.max(lower.getZ(), upper.getZ()) + 1.0f;

        Color color = getFaceColor(region);
        Matrix4f matrix = pose.pose();

        // Main bounding box faces
        renderBoxFaces(consumer, matrix, minX, minY, minZ, maxX, maxY, maxZ, color);

        // 8 Corner marker cube faces
        renderCornerMarkerFaces(consumer, matrix, minX, minY, minZ, color);
        renderCornerMarkerFaces(consumer, matrix, maxX, minY, minZ, color);
        renderCornerMarkerFaces(consumer, matrix, minX, minY, maxZ, color);
        renderCornerMarkerFaces(consumer, matrix, maxX, minY, maxZ, color);

        renderCornerMarkerFaces(consumer, matrix, minX, maxY, minZ, color);
        renderCornerMarkerFaces(consumer, matrix, maxX, maxY, minZ, color);
        renderCornerMarkerFaces(consumer, matrix, minX, maxY, maxZ, color);
        renderCornerMarkerFaces(consumer, matrix, maxX, maxY, maxZ, color);
    }
}

package net.onelitefeather.ducula.client.render.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Vec3i;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.shape.PointShape;

/**
 * Render slice responsible for rendering {@link PointShape} regions (markers).
 *
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
public class PointRender extends AbstractShapeRender<PointShape> {

    private static final float OFFSET_MIN = 0.35f;
    private static final float OFFSET_MAX = 0.65f;

    @Override
    public void renderOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            PointShape point
    ) {
        Vec3i pos = point.position();
        float minX = pos.getX() + OFFSET_MIN;
        float minY = pos.getY() + OFFSET_MIN;
        float minZ = pos.getZ() + OFFSET_MIN;
        float maxX = pos.getX() + OFFSET_MAX;
        float maxY = pos.getY() + OFFSET_MAX;
        float maxZ = pos.getZ() + OFFSET_MAX;

        renderBoxOutline(pose, consumer, minX, minY, minZ, maxX, maxY, maxZ, getOutlineColor(region));
    }

    @Override
    public void renderFaces(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            PointShape point
    ) {
        Vec3i pos = point.position();
        float minX = pos.getX() + OFFSET_MIN;
        float minY = pos.getY() + OFFSET_MIN;
        float minZ = pos.getZ() + OFFSET_MIN;
        float maxX = pos.getX() + OFFSET_MAX;
        float maxY = pos.getY() + OFFSET_MAX;
        float maxZ = pos.getZ() + OFFSET_MAX;

        renderBoxFaces(consumer, pose.pose(), minX, minY, minZ, maxX, maxY, maxZ, getFaceColor(region));
    }
}

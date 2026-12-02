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
        renderBoxOutline(pose, consumer, getBounds(point), getOutlineColor(region), getLineWidth(region));
    }

    @Override
    public void renderFaces(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            PointShape point
    ) {
        renderBoxFaces(consumer, pose.pose(), getBounds(point), getFaceColor(region));
    }

    private Bounds getBounds(PointShape point) {
        Vec3i pos = point.position();
        return new Bounds(
                pos.getX() + OFFSET_MIN,
                pos.getY() + OFFSET_MIN,
                pos.getZ() + OFFSET_MIN,
                pos.getX() + OFFSET_MAX,
                pos.getY() + OFFSET_MAX,
                pos.getZ() + OFFSET_MAX
        );
    }
}

package net.onelitefeather.ducula.client.render.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Vec3i;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.shape.CuboidShape;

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
        renderBoxWithCornersOutline(pose, consumer, getBounds(cuboid), getOutlineColor(region));
    }

    @Override
    public void renderFaces(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            CuboidShape cuboid
    ) {
        renderBoxWithCornersFaces(consumer, pose.pose(), getBounds(cuboid), getFaceColor(region));
    }

    private Bounds getBounds(CuboidShape cuboid) {
        Vec3i l = cuboid.lower();
        Vec3i u = cuboid.upper();
        return new Bounds(
                Math.min(l.getX(), u.getX()),
                Math.min(l.getY(), u.getY()),
                Math.min(l.getZ(), u.getZ()),
                Math.max(l.getX(), u.getX()) + 1.0f,
                Math.max(l.getY(), u.getY()) + 1.0f,
                Math.max(l.getZ(), u.getZ()) + 1.0f
        );
    }
}

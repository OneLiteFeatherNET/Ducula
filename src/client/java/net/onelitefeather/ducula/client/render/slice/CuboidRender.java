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

    // A single block is drawn slightly larger, so its outline isn't hidden by the block itself
    private static final float BLOCK_GROWTH = 0.002f;

    @Override
    public void renderOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            CuboidShape cuboid
    ) {
        float lineWidth = getLineWidth(region);
        if (isSingleBlock(cuboid)) {
            renderBoxOutline(pose, consumer, getBounds(cuboid), getOutlineColor(region), lineWidth);
            return;
        }
        renderBoxWithCornersOutline(pose, consumer, getBounds(cuboid), getOutlineColor(region), lineWidth);
    }

    @Override
    public void renderFaces(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            CuboidShape cuboid
    ) {
        boolean wallsOnly = isWallsOnly(region);
        if (isSingleBlock(cuboid)) {
            if (wallsOnly) {
                renderBoxWalls(consumer, pose.pose(), getBounds(cuboid), getFaceColor(region));
            } else {
                renderBoxFaces(consumer, pose.pose(), getBounds(cuboid), getFaceColor(region));
            }
            return;
        }
        renderBoxWithCornersFaces(consumer, pose.pose(), getBounds(cuboid), getFaceColor(region), wallsOnly);
    }

    private Bounds getBounds(CuboidShape cuboid) {
        Vec3i l = cuboid.lower();
        Vec3i u = cuboid.upper();
        float growth = isSingleBlock(cuboid) ? BLOCK_GROWTH : 0;
        return new Bounds(
                Math.min(l.getX(), u.getX()) - growth,
                Math.min(l.getY(), u.getY()) - growth,
                Math.min(l.getZ(), u.getZ()) - growth,
                Math.max(l.getX(), u.getX()) + 1.0f + growth,
                Math.max(l.getY(), u.getY()) + 1.0f + growth,
                Math.max(l.getZ(), u.getZ()) + 1.0f + growth
        );
    }

    private static boolean isSingleBlock(CuboidShape cuboid) {
        return cuboid.lower().equals(cuboid.upper());
    }
}

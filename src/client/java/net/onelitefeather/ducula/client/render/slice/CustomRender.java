package net.onelitefeather.ducula.client.render.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Vec3i;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.shape.CustomShape;

import java.util.List;

/**
 * Render slice for {@link CustomShape} regions. The points are connected by lines which run over the middle of
 * the top face of their blocks, the path stays open and nothing is filled. The alpha of the region color is kept, so a path can be shown
 * fainter than other regions.
 *
 * @author theEvilReaper
 * @version 1.0.0
 * @since 0.1.0
 */
public class CustomRender extends AbstractShapeRender<CustomShape> {

    private static final float BLOCK_CENTER = 0.5f;
    // Lifts the line slightly above the top face, so it isn't hidden by the block itself
    static final float SURFACE_OFFSET = 0.02f;
    private static final float BLOCK_TOP = 1 + SURFACE_OFFSET;

    @Override
    public void renderOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            CustomShape shape
    ) {
        List<Vec3i> points = shape.points();
        for (int i = 0; i < points.size() - 1; i++) {
            Vec3i from = points.get(i);
            Vec3i to = points.get(i + 1);
            renderLine(pose, consumer,
                    from.getX() + BLOCK_CENTER, from.getY() + BLOCK_TOP, from.getZ() + BLOCK_CENTER,
                    to.getX() + BLOCK_CENTER, to.getY() + BLOCK_TOP, to.getZ() + BLOCK_CENTER,
                    region.color(), getLineWidth(region));
        }
    }

    @Override
    public void renderFaces(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            CustomShape shape
    ) {
        // A path has no faces
    }
}

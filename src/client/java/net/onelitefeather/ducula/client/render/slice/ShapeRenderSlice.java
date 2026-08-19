package net.onelitefeather.ducula.client.render.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.shape.Shape;

/**
 * A render slice handles the graphical rendering (outlines and faces) for a specific {@link Shape} type.
 *
 * @param <T> the shape type handled by this slice
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
public interface ShapeRenderSlice<T extends Shape> {

    /**
     * Renders the wireframe outline for the given shape.
     *
     * @param pose the current matrix pose
     * @param consumer the vertex consumer for line rendering
     * @param region the region being rendered
     * @param shape the concrete shape instance
     */
    void renderOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            T shape
    );

    /**
     * Renders the filled or translucent faces for the given shape.
     *
     * @param pose the current matrix pose
     * @param consumer the vertex consumer for face rendering
     * @param region the region being rendered
     * @param shape the concrete shape instance
     */
    void renderFaces(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region,
            T shape
    );
}

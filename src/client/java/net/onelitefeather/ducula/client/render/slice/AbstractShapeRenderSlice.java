package net.onelitefeather.ducula.client.render.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.shape.Shape;
import org.joml.Matrix4f;

import java.awt.Color;

/**
 * Base abstract class providing common vertex and rendering helper methods for {@link ShapeRenderSlice} implementations.
 *
 * @param <T> the shape type
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
public abstract class AbstractShapeRenderSlice<T extends Shape> implements ShapeRenderSlice<T> {

    protected static final float DEFAULT_LINE_WIDTH = 2.0f;
    protected static final float MIN_OUTLINE_ALPHA = 0.85f;
    protected static final float FACE_ALPHA_MULTIPLIER = 0.3f;
    protected static final float MAX_FACE_ALPHA = 0.3f;

    protected void renderLine(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float red, float green, float blue, float alpha
    ) {
        renderLine(pose, consumer, x1, y1, z1, x2, y2, z2, red, green, blue, alpha, DEFAULT_LINE_WIDTH);
    }

    protected void renderLine(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float red, float green, float blue, float alpha,
            float lineWidth
    ) {
        Matrix4f matrix = pose.pose();
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float nx = len > 0 ? dx / len : 0.0f;
        float ny = len > 0 ? dy / len : 1.0f;
        float nz = len > 0 ? dz / len : 0.0f;

        consumer.addVertex(matrix, x1, y1, z1)
                .setColor(red, green, blue, alpha)
                .setNormal(pose, nx, ny, nz)
                .setLineWidth(lineWidth);
        consumer.addVertex(matrix, x2, y2, z2)
                .setColor(red, green, blue, alpha)
                .setNormal(pose, nx, ny, nz)
                .setLineWidth(lineWidth);
    }

    protected void renderQuad(
            VertexConsumer consumer,
            Matrix4f matrix,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float x4, float y4, float z4,
            float red, float green, float blue, float alpha
    ) {
        consumer.addVertex(matrix, x1, y1, z1).setColor(red, green, blue, alpha);
        consumer.addVertex(matrix, x2, y2, z2).setColor(red, green, blue, alpha);
        consumer.addVertex(matrix, x3, y3, z3).setColor(red, green, blue, alpha);
        consumer.addVertex(matrix, x4, y4, z4).setColor(red, green, blue, alpha);
    }

    protected void renderTriangle(
            VertexConsumer consumer,
            Matrix4f matrix,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float red, float green, float blue, float alpha
    ) {
        consumer.addVertex(matrix, x1, y1, z1).setColor(red, green, blue, alpha);
        consumer.addVertex(matrix, x2, y2, z2).setColor(red, green, blue, alpha);
        consumer.addVertex(matrix, x3, y3, z3).setColor(red, green, blue, alpha);
        consumer.addVertex(matrix, x1, y1, z1).setColor(red, green, blue, alpha);
    }

    protected float[] getOutlineColorComponents(Region region) {
        Color color = region.color();
        float red = color.getRed() / 255.0f;
        float green = color.getGreen() / 255.0f;
        float blue = color.getBlue() / 255.0f;
        float alpha = Math.max(color.getAlpha() / 255.0f, MIN_OUTLINE_ALPHA);
        return new float[]{red, green, blue, alpha};
    }

    protected float[] getFaceColorComponents(Region region) {
        Color color = region.color();
        float red = color.getRed() / 255.0f;
        float green = color.getGreen() / 255.0f;
        float blue = color.getBlue() / 255.0f;
        float alpha = Math.min((color.getAlpha() / 255.0f) * FACE_ALPHA_MULTIPLIER, MAX_FACE_ALPHA);
        return new float[]{red, green, blue, alpha};
    }
}

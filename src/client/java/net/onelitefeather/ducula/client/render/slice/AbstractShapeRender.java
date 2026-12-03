package net.onelitefeather.ducula.client.render.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.RegionFlags;
import net.onelitefeather.ducula.region.shape.Shape;
import org.joml.Matrix4f;

import java.awt.Color;

/**
 * Base abstract class providing common vertex and rendering helper methods for {@link ShapeRender} implementations.
 *
 * @param <T> the shape type
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
public abstract class AbstractShapeRender<T extends Shape> implements ShapeRender<T> {

    protected static final float DEFAULT_LINE_WIDTH = 2.0f;
    protected static final float HIGHLIGHT_LINE_WIDTH = 3.0f;
    protected static final float CORNER_LINE_WIDTH = 4.0f;
    protected static final float CORNER_MARKER_SIZE = 0.12f;
    protected static final float MIN_OUTLINE_ALPHA = 0.85f;
    protected static final float FACE_ALPHA_MULTIPLIER = 0.3f;
    protected static final float MAX_FACE_ALPHA = 0.3f;
    protected static final float WALL_ALPHA_MULTIPLIER = 0.15f;
    protected static final float MAX_WALL_ALPHA = 0.15f;
    protected static final float HIGHLIGHT_ALPHA_MULTIPLIER = 2.0f;
    protected static final float MAX_HIGHLIGHT_ALPHA = 0.45f;
    protected static final long HIGHLIGHT_FADE_MILLIS = 200;
    protected static final float MARKER_BRIGHTNESS = 0.6f;
    protected static final float MARKER_GROWTH = 0.002f;

    public record Bounds(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {}

    /**
     * Returns the color of the edges. Highlighted regions are drawn fully opaque.
     *
     * @param region the region
     * @return the color of the edges
     */
    protected Color getOutlineColor(Region region) {
        Color c = region.color();
        float normal = Math.max(c.getAlpha() / 255.0f, MIN_OUTLINE_ALPHA);
        float alpha = lerp(normal, 1.0f, highlightProgress(region));
        return new Color(c.getRed() / 255.0f, c.getGreen() / 255.0f, c.getBlue() / 255.0f, alpha);
    }

    /**
     * Returns an opaque and brighter variant of the region color, so markers stand out from the faces.
     *
     * @param region the region
     * @return the color of the markers
     */
    protected Color getMarkerColor(Region region) {
        Color c = region.color();
        return new Color(brighten(c.getRed()), brighten(c.getGreen()), brighten(c.getBlue()), 255);
    }

    private static int brighten(int channel) {
        return channel + Math.round((255 - channel) * MARKER_BRIGHTNESS);
    }

    /**
     * Returns the color of the faces. Regions which only show their walls get a lighter color, so the area behind
     * them stays visible. Highlighted regions get a stronger color.
     *
     * @param region the region
     * @return the color of the faces
     */
    protected Color getFaceColor(Region region) {
        Color c = region.color();
        boolean wallsOnly = isWallsOnly(region);
        float multiplier = wallsOnly ? WALL_ALPHA_MULTIPLIER : FACE_ALPHA_MULTIPLIER;
        float max = wallsOnly ? MAX_WALL_ALPHA : MAX_FACE_ALPHA;
        float alpha = Math.min((c.getAlpha() / 255.0f) * multiplier, max);
        float highlighted = Math.min(alpha * HIGHLIGHT_ALPHA_MULTIPLIER, MAX_HIGHLIGHT_ALPHA);
        alpha = lerp(alpha, highlighted, highlightProgress(region));
        return new Color(c.getRed() / 255.0f, c.getGreen() / 255.0f, c.getBlue() / 255.0f, alpha);
    }

    /**
     * Checks if the region is drawn with its edges and side walls only, without a bottom and top face.
     *
     * @param region the region
     * @return {@code true} if the bottom and top faces are left out
     */
    protected static boolean isWallsOnly(Region region) {
        return region.hasFlag(RegionFlags.WALLS_ONLY);
    }

    /**
     * Checks if the region is highlighted, for example the room in which the player stands and its markers.
     *
     * @param region the region
     * @return {@code true} if the region is highlighted
     */
    protected static boolean isHighlighted(Region region) {
        return region.isHighlighted();
    }

    /**
     * Returns the width of the edges. Highlighted regions get thicker edges.
     *
     * @param region the region
     * @return the width of the edges
     */
    protected static float getLineWidth(Region region) {
        return lerp(DEFAULT_LINE_WIDTH, HIGHLIGHT_LINE_WIDTH, highlightProgress(region));
    }

    /**
     * Returns how far the highlight of the region is shown, faded over {@link #HIGHLIGHT_FADE_MILLIS} after it changed.
     *
     * @param region the region
     * @return {@code 0} if the region isn't highlighted, {@code 1} if it's fully highlighted
     */
    protected static float highlightProgress(Region region) {
        return highlightProgress(region, System.currentTimeMillis());
    }

    static float highlightProgress(Region region, long now) {
        boolean highlighted = isHighlighted(region);
        long changedAt = region.highlightChangedAt();
        if (changedAt == 0) {
            return highlighted ? 1.0f : 0.0f;
        }
        float progress = Math.clamp((now - changedAt) / (float) HIGHLIGHT_FADE_MILLIS, 0.0f, 1.0f);
        return highlighted ? progress : 1.0f - progress;
    }

    private static float lerp(float from, float to, float progress) {
        return from + (to - from) * progress;
    }

    protected void renderLine(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            Color color
    ) {
        renderLine(pose, consumer, x1, y1, z1, x2, y2, z2, color, DEFAULT_LINE_WIDTH);
    }

    protected void renderLine(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            Color color,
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

        int r = color.getRed(), g = color.getGreen(), b = color.getBlue(), a = color.getAlpha();

        consumer.addVertex(matrix, x1, y1, z1)
                .setColor(r, g, b, a)
                .setNormal(pose, nx, ny, nz)
                .setLineWidth(lineWidth);
        consumer.addVertex(matrix, x2, y2, z2)
                .setColor(r, g, b, a)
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
            Color color
    ) {
        int r = color.getRed(), g = color.getGreen(), b = color.getBlue(), a = color.getAlpha();
        consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x2, y2, z2).setColor(r, g, b, a);
        consumer.addVertex(matrix, x3, y3, z3).setColor(r, g, b, a);
        consumer.addVertex(matrix, x4, y4, z4).setColor(r, g, b, a);
    }

    protected void renderBoxOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Bounds b,
            Color color
    ) {
        renderBoxOutline(pose, consumer, b, color, DEFAULT_LINE_WIDTH);
    }

    protected void renderBoxOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Bounds b,
            Color color,
            float lineWidth
    ) {
        renderBoxOutline(pose, consumer, b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ(), color, lineWidth);
    }

    protected void renderBoxOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            float minX, float minY, float minZ,
            float maxX, float maxY, float maxZ,
            Color color
    ) {
        renderBoxOutline(pose, consumer, minX, minY, minZ, maxX, maxY, maxZ, color, DEFAULT_LINE_WIDTH);
    }

    protected void renderBoxOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            float minX, float minY, float minZ,
            float maxX, float maxY, float maxZ,
            Color color,
            float lineWidth
    ) {
        // Bottom rectangle
        renderLine(pose, consumer, minX, minY, minZ, maxX, minY, minZ, color, lineWidth);
        renderLine(pose, consumer, maxX, minY, minZ, maxX, minY, maxZ, color, lineWidth);
        renderLine(pose, consumer, maxX, minY, maxZ, minX, minY, maxZ, color, lineWidth);
        renderLine(pose, consumer, minX, minY, maxZ, minX, minY, minZ, color, lineWidth);

        // Top rectangle
        renderLine(pose, consumer, minX, maxY, minZ, maxX, maxY, minZ, color, lineWidth);
        renderLine(pose, consumer, maxX, maxY, minZ, maxX, maxY, maxZ, color, lineWidth);
        renderLine(pose, consumer, maxX, maxY, maxZ, minX, maxY, maxZ, color, lineWidth);
        renderLine(pose, consumer, minX, maxY, maxZ, minX, maxY, minZ, color, lineWidth);

        // Vertical pillars
        renderLine(pose, consumer, minX, minY, minZ, minX, maxY, minZ, color, lineWidth);
        renderLine(pose, consumer, maxX, minY, minZ, maxX, maxY, minZ, color, lineWidth);
        renderLine(pose, consumer, maxX, minY, maxZ, maxX, maxY, maxZ, color, lineWidth);
        renderLine(pose, consumer, minX, minY, maxZ, minX, maxY, maxZ, color, lineWidth);
    }

    protected void renderBoxFaces(
            VertexConsumer consumer,
            Matrix4f matrix,
            Bounds b,
            Color color
    ) {
        renderBoxFaces(consumer, matrix, b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ(), color);
    }

    protected void renderBoxFaces(
            VertexConsumer consumer,
            Matrix4f matrix,
            float minX, float minY, float minZ,
            float maxX, float maxY, float maxZ,
            Color color
    ) {
        // Bottom face (y1)
        renderQuad(consumer, matrix, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, color);

        // Top face (y2)
        renderQuad(consumer, matrix, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, minX, maxY, minZ, color);

        renderBoxWalls(consumer, matrix, minX, minY, minZ, maxX, maxY, maxZ, color);
    }

    /**
     * Renders the four side walls of the box, without the bottom and top face.
     *
     * @param consumer the face consumer
     * @param matrix   the current matrix
     * @param b        the bounds of the box
     * @param color    the color of the walls
     */
    protected void renderBoxWalls(
            VertexConsumer consumer,
            Matrix4f matrix,
            Bounds b,
            Color color
    ) {
        renderBoxWalls(consumer, matrix, b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ(), color);
    }

    protected void renderBoxWalls(
            VertexConsumer consumer,
            Matrix4f matrix,
            float minX, float minY, float minZ,
            float maxX, float maxY, float maxZ,
            Color color
    ) {
        // North face (z1)
        renderQuad(consumer, matrix, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ, color);

        // South face (z2)
        renderQuad(consumer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, minX, minY, maxZ, color);

        // West face (x1)
        renderQuad(consumer, matrix, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, minX, minY, minZ, color);

        // East face (x2)
        renderQuad(consumer, matrix, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, color);
    }

    protected void renderBoxWithCornersOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Bounds b,
            Color color,
            float lineWidth
    ) {
        renderBoxOutline(pose, consumer, b, color, lineWidth);
        renderCornerMarkerOutline(pose, consumer, b.minX(), b.minY(), b.minZ(), color);
        renderCornerMarkerOutline(pose, consumer, b.maxX(), b.minY(), b.minZ(), color);
        renderCornerMarkerOutline(pose, consumer, b.minX(), b.minY(), b.maxZ(), color);
        renderCornerMarkerOutline(pose, consumer, b.maxX(), b.minY(), b.maxZ(), color);

        renderCornerMarkerOutline(pose, consumer, b.minX(), b.maxY(), b.minZ(), color);
        renderCornerMarkerOutline(pose, consumer, b.maxX(), b.maxY(), b.minZ(), color);
        renderCornerMarkerOutline(pose, consumer, b.minX(), b.maxY(), b.maxZ(), color);
        renderCornerMarkerOutline(pose, consumer, b.maxX(), b.maxY(), b.maxZ(), color);
    }

    protected void renderBoxWithCornersFaces(
            VertexConsumer consumer,
            Matrix4f matrix,
            Bounds b,
            Color color,
            boolean wallsOnly
    ) {
        if (wallsOnly) {
            renderBoxWalls(consumer, matrix, b, color);
        } else {
            renderBoxFaces(consumer, matrix, b, color);
        }
        renderCornerMarkerFaces(consumer, matrix, b.minX(), b.minY(), b.minZ(), color);
        renderCornerMarkerFaces(consumer, matrix, b.maxX(), b.minY(), b.minZ(), color);
        renderCornerMarkerFaces(consumer, matrix, b.minX(), b.minY(), b.maxZ(), color);
        renderCornerMarkerFaces(consumer, matrix, b.maxX(), b.minY(), b.maxZ(), color);

        renderCornerMarkerFaces(consumer, matrix, b.minX(), b.maxY(), b.minZ(), color);
        renderCornerMarkerFaces(consumer, matrix, b.maxX(), b.maxY(), b.minZ(), color);
        renderCornerMarkerFaces(consumer, matrix, b.minX(), b.maxY(), b.maxZ(), color);
        renderCornerMarkerFaces(consumer, matrix, b.maxX(), b.maxY(), b.maxZ(), color);
    }

    /**
     * Renders the outline of the whole block at the given position, slightly enlarged so it isn't hidden by the
     * block itself.
     *
     * @param pose     the current pose
     * @param consumer the line consumer
     * @param x        the block x coordinate
     * @param y        the block y coordinate
     * @param z        the block z coordinate
     * @param color    the color of the outline
     */
    protected void renderBlockMarkerOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            int x, int y, int z,
            Color color
    ) {
        renderBoxOutline(
                pose, consumer,
                x - MARKER_GROWTH, y - MARKER_GROWTH, z - MARKER_GROWTH,
                x + 1 + MARKER_GROWTH, y + 1 + MARKER_GROWTH, z + 1 + MARKER_GROWTH,
                color, CORNER_LINE_WIDTH
        );
    }

    protected void renderCornerMarkerOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            float x, float y, float z,
            Color color
    ) {
        renderBoxOutline(
                pose, consumer,
                x - CORNER_MARKER_SIZE, y - CORNER_MARKER_SIZE, z - CORNER_MARKER_SIZE,
                x + CORNER_MARKER_SIZE, y + CORNER_MARKER_SIZE, z + CORNER_MARKER_SIZE,
                color
        );
    }

    protected void renderCornerMarkerFaces(
            VertexConsumer consumer,
            Matrix4f matrix,
            float x, float y, float z,
            Color color
    ) {
        renderBoxFaces(
                consumer, matrix,
                x - CORNER_MARKER_SIZE, y - CORNER_MARKER_SIZE, z - CORNER_MARKER_SIZE,
                x + CORNER_MARKER_SIZE, y + CORNER_MARKER_SIZE, z + CORNER_MARKER_SIZE,
                color
        );
    }
}

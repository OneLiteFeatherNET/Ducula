package net.onelitefeather.ducula.client.render.slice;

import net.minecraft.core.Vec3i;

import java.util.List;

/**
 * The footprint of a polygon, computed once and drawn every frame.
 *
 * @param outline   the outer corners of the footprint
 * @param triangles the triangles which fill the footprint, as indices into the outline
 */
record PolygonGeometry(List<PolygonFootprint.Point> outline, List<int[]> triangles) {

    static PolygonGeometry of(List<Vec3i> vertices) {
        List<PolygonFootprint.Point> outline = PolygonFootprint.outline(vertices);
        return new PolygonGeometry(outline, PolygonFootprint.triangulate(outline));
    }
}

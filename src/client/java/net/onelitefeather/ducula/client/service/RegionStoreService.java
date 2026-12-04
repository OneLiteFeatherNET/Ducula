package net.onelitefeather.ducula.client.service;

import net.minecraft.core.Vec3i;
import net.onelitefeather.ducula.client.DuculaModClient;
import net.onelitefeather.ducula.client.network.packet.RegionAddPayload;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.RegionFlags;
import net.onelitefeather.ducula.region.shape.CuboidShape;
import net.onelitefeather.ducula.region.shape.CustomShape;
import net.onelitefeather.ducula.region.shape.PointShape;
import net.onelitefeather.ducula.region.shape.PolygonShape;
import net.onelitefeather.ducula.region.shape.Shape;
import net.onelitefeather.ducula.region.type.RegionType;
import org.jetbrains.annotations.Nullable;

import java.awt.Color;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stores the regions which the server sent. A region with a parent is removed together with its parent and is
 * highlighted while its parent is highlighted.
 */
public class RegionStoreService {

    // Polygons with more corners are rejected, their triangulation would be too expensive
    static final int MAX_POLYGON_CORNERS = 512;

    private final Map<UUID, Region> regions = new ConcurrentHashMap<>();

    // The ids of the children of each parent, so children are found without looking at every region
    private final Map<UUID, Set<UUID>> children = new ConcurrentHashMap<>();

    public void add(Region region) {
        Region previous = this.regions.put(region.id(), region);
        if (previous != null) {
            unlinkFromParent(previous);
        }
        linkToParent(region);
        updateChildren(region);
    }

    public void addAndBuild(RegionAddPayload payload) {
        Region region = createRegionFromPayload(payload);
        if (region != null) {
            this.add(region);
            DuculaModClient.LOGGER.debug("Successfully added region to store: id={}, type={}, shape={}, totalRegions={}",
                    region.id(), region.type(), region.shape(), this.regions.size());
        } else {
            DuculaModClient.LOGGER.warn("Failed to create region from payload: id={}, shapeType={}",
                    payload.regionId(), payload.shapeType());
        }
    }

    /**
     * Removes the region and all regions below it.
     *
     * @param uuid the identifier of the region
     */
    public void remove(UUID uuid) {
        // Iterative, so long chains of children can not overflow the stack
        Deque<UUID> pending = new ArrayDeque<>();
        pending.push(uuid);
        while (!pending.isEmpty()) {
            UUID id = pending.pop();
            Region removed = this.regions.remove(id);
            if (removed != null) {
                unlinkFromParent(removed);
            }
            Set<UUID> childIds = this.children.remove(id);
            if (childIds != null) {
                childIds.forEach(pending::push);
            }
        }
    }

    public void clear() {
        this.regions.clear();
        this.children.clear();
    }

    public void readBatch(List<RegionAddPayload> batch) {
        for (RegionAddPayload payload : batch) {
            addAndBuild(payload);
        }
    }

    public Collection<Region> getAll() {
        return Collections.unmodifiableCollection(this.regions.values());
    }

    public Optional<Region> get(UUID uuid) {
        return Optional.ofNullable(this.regions.get(uuid));
    }

    public int size() {
        return this.regions.size();
    }

    /**
     * Returns the time when the highlight of the region changed. A region which replaces another one with a different
     * highlight gets the current time, so the change is faded. Otherwise the time of the replaced region is kept.
     *
     * @param payload the payload of the new region
     * @return the time in milliseconds or {@code 0} if the highlight never changed
     */
    private long highlightChangedAt(RegionAddPayload payload, boolean parentHighlighted) {
        Region previous = this.regions.get(payload.regionId());
        if (previous == null) {
            return 0;
        }
        boolean highlighted = RegionFlags.has(payload.flags(), RegionFlags.HIGHLIGHT) || parentHighlighted;
        if (previous.isHighlighted() != highlighted) {
            return System.currentTimeMillis();
        }
        return previous.highlightChangedAt();
    }

    private boolean isHighlighted(@Nullable UUID regionId) {
        if (regionId == null) return false;
        Region region = this.regions.get(regionId);
        return region != null && region.isHighlighted();
    }

    /**
     * Passes the highlight of the region on to the regions below it. A child which arrived before its parent gets
     * the highlight of the parent this way as well.
     *
     * @param parent the region whose children are updated
     */
    private void linkToParent(Region region) {
        if (region.parentId() != null) {
            this.children.computeIfAbsent(region.parentId(), id -> ConcurrentHashMap.newKeySet()).add(region.id());
        }
    }

    private void unlinkFromParent(Region region) {
        if (region.parentId() == null) {
            return;
        }
        this.children.computeIfPresent(region.parentId(), (id, childIds) -> {
            childIds.remove(region.id());
            return childIds.isEmpty() ? null : childIds;
        });
    }

    private void updateChildren(Region root) {
        // Iterative, so long chains of children can not overflow the stack
        Deque<Region> pending = new ArrayDeque<>();
        pending.push(root);
        while (!pending.isEmpty()) {
            updateDirectChildren(pending.pop(), pending);
        }
    }

    private void updateDirectChildren(Region parent, Deque<Region> pending) {
        Set<UUID> childIds = this.children.get(parent.id());
        if (childIds == null) {
            return;
        }
        boolean highlighted = parent.isHighlighted();
        for (UUID childId : childIds) {
            Region child = this.regions.get(childId);
            if (child == null || child.parentHighlighted() == highlighted) {
                continue;
            }
            boolean changed = child.isHighlighted() != (child.hasFlag(RegionFlags.HIGHLIGHT) || highlighted);
            Region updated = Region.builder(child.type())
                    .id(child.id())
                    .color(child.color())
                    .shape(child.shape())
                    .label(child.label())
                    .flags(child.flags())
                    // The child fades together with its parent
                    .highlightChangedAt(changed ? parent.highlightChangedAt() : child.highlightChangedAt())
                    .parentId(child.parentId())
                    .parentHighlighted(highlighted)
                    .build();
            this.regions.put(updated.id(), updated);
            pending.push(updated);
        }
    }

    private @Nullable Region createRegionFromPayload(RegionAddPayload payload) {
        RegionType regionType = RegionType.byShapeType(payload.shapeType());
        if (regionType == null) {
            regionType = RegionType.CUBOID;
        }

        Shape shape = createShapeFromPayload(payload);
        if (shape == null) {
            return null;
        }

        Color color = new Color(payload.color(), true);
        boolean parentHighlighted = isHighlighted(payload.parentId());

        return Region.builder(regionType)
                .id(payload.regionId())
                .color(color)
                .shape(shape)
                .label(readLabel(payload))
                .flags(payload.flags())
                .highlightChangedAt(highlightChangedAt(payload, parentHighlighted))
                .parentId(payload.parentId())
                .parentHighlighted(parentHighlighted)
                .build();
    }

    private static @Nullable String readLabel(RegionAddPayload payload) {
        byte[] metadata = payload.metadata();
        if (!RegionFlags.has(payload.flags(), RegionFlags.LABELED) || metadata == null || metadata.length == 0) {
            return null;
        }
        return new String(metadata, StandardCharsets.UTF_8);
    }

    private @Nullable Shape createShapeFromPayload(RegionAddPayload payload) {
        double[] points = payload.points();
        if (points == null || points.length < 3) {
            return null;
        }

        if (payload.shapeType() == RegionType.POINT.shapeType()) {
            Vec3i pos = new Vec3i((int) Math.floor(points[0]), (int) Math.floor(points[1]), (int) Math.floor(points[2]));
            return new PointShape(pos);
        }

        if (payload.shapeType() == RegionType.CUSTOM.shapeType()) {
            List<Vec3i> path = new ArrayList<>(points.length / 3);
            for (int i = 0; i + 2 < points.length; i += 3) {
                path.add(new Vec3i((int) Math.floor(points[i]), (int) Math.floor(points[i + 1]), (int) Math.floor(points[i + 2])));
            }
            return new CustomShape(path);
        }

        if (payload.shapeType() == RegionType.POLYGON.shapeType()) {
            int vertexCount = points.length / 3;
            if (vertexCount >= 3) {
                double yMin = Double.MAX_VALUE;
                double yMax = -Double.MAX_VALUE;
                for (int i = 0; i < vertexCount; i++) {
                    double y = points[i * 3 + 1];
                    yMin = Math.min(yMin, y);
                    yMax = Math.max(yMax, y);
                }
                // The points may contain every corner twice (bottom and top). A corner may also appear twice in the
                // outline itself, e.g. at the start of a dead end, so only the repeated top half is dropped.
                int cornerCount = repeatsBottomCorners(points, vertexCount) ? vertexCount / 2 : vertexCount;
                List<Vec3i> corners = new ArrayList<>(cornerCount);
                for (int i = 0; i < cornerCount; i++) {
                    corners.add(new Vec3i((int) Math.floor(points[i * 3]), 0, (int) Math.floor(points[i * 3 + 2])));
                }
                if (corners.size() > MAX_POLYGON_CORNERS) {
                    DuculaModClient.LOGGER.warn("Polygon {} has {} corners, at most {} are allowed",
                            payload.regionId(), corners.size(), MAX_POLYGON_CORNERS);
                    return null;
                }
                if (corners.size() >= 3) {
                    int bottom = (int) Math.floor(yMin);
                    List<Vec3i> vertices = new ArrayList<>(corners.size());
                    for (Vec3i corner : corners) {
                        vertices.add(new Vec3i(corner.getX(), bottom, corner.getZ()));
                    }
                    return new PolygonShape(vertices, yMin, yMax);
                }
            }
        }

        if (points.length >= 6) {
            int minX = (int) Math.floor(Math.min(points[0], points[3]));
            int minY = (int) Math.floor(Math.min(points[1], points[4]));
            int minZ = (int) Math.floor(Math.min(points[2], points[5]));

            int maxX = (int) Math.floor(Math.max(points[0], points[3]));
            int maxY = (int) Math.floor(Math.max(points[1], points[4]));
            int maxZ = (int) Math.floor(Math.max(points[2], points[5]));

            Vec3i lower = new Vec3i(minX, minY, minZ);
            Vec3i upper = new Vec3i(maxX, maxY, maxZ);
            int length = Math.max(maxX - minX, Math.max(maxY - minY, maxZ - minZ));

            return new CuboidShape(lower, upper, length);
        } else if (points.length >= 3) {
            Vec3i pos = new Vec3i((int) Math.floor(points[0]), (int) Math.floor(points[1]), (int) Math.floor(points[2]));
            return new CuboidShape(pos, pos, 0);
        }

        return null;
    }

    /**
     * Checks if the second half of the points repeats the corners of the first half, which is how the server sends
     * the bottom and the top of a polygon.
     */
    private static boolean repeatsBottomCorners(double[] points, int vertexCount) {
        if (vertexCount % 2 != 0) {
            return false;
        }
        int half = vertexCount / 2;
        for (int i = 0; i < half; i++) {
            int bottom = i * 3;
            int top = (i + half) * 3;
            if (Math.floor(points[bottom]) != Math.floor(points[top])
                    || Math.floor(points[bottom + 2]) != Math.floor(points[top + 2])) {
                return false;
            }
        }
        return true;
    }
}

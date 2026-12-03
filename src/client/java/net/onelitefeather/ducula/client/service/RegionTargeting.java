package net.onelitefeather.ducula.client.service;

import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.RegionFlags;
import net.onelitefeather.ducula.region.shape.CuboidShape;
import net.onelitefeather.ducula.region.shape.PointShape;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Optional;

/**
 * Finds the selectable region the player looks at. Blocks between the player and the region are ignored, so a
 * region can be selected through walls.
 */
public final class RegionTargeting {

    /**
     * The distance in which a region can be selected.
     */
    public static final double REACH_DISTANCE = 20.0;

    /**
     * Returns the nearest region with the {@link RegionFlags#SELECTABLE} flag which the view hits within the reach.
     *
     * @param regions   the regions to check
     * @param eye       the position of the eyes
     * @param direction the view direction
     * @return the region or an empty optional if the view hits no selectable region
     */
    public static Optional<Region> target(Collection<Region> regions, Vec3 eye, Vec3 direction) {
        Vec3 end = eye.add(direction.normalize().scale(REACH_DISTANCE));
        Region nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Region region : regions) {
            if (!region.hasFlag(RegionFlags.SELECTABLE)) continue;
            AABB box = boxOf(region);
            if (box == null) continue;
            double distance = box.contains(eye) ? 0 : box.clip(eye, end).map(eye::distanceTo).orElse(Double.MAX_VALUE);
            if (distance < nearestDistance) {
                nearest = region;
                nearestDistance = distance;
            }
        }
        return Optional.ofNullable(nearest);
    }

    /**
     * Returns the box which the blocks of the region fill.
     *
     * @param region the region
     * @return the box or {@code null} if the shape of the region can't be selected
     */
    private static @Nullable AABB boxOf(Region region) {
        return switch (region.shape()) {
            case PointShape(Vec3i position) -> new AABB(Vec3.atLowerCornerOf(position), Vec3.atLowerCornerOf(position.offset(1, 1, 1)));
            case CuboidShape cuboid -> new AABB(Vec3.atLowerCornerOf(cuboid.lower()), Vec3.atLowerCornerOf(cuboid.upper().offset(1, 1, 1)));
            default -> null;
        };
    }

    private RegionTargeting() {
    }
}

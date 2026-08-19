package net.onelitefeather.ducula.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import net.onelitefeather.ducula.client.render.slice.CuboidRenderSlice;
import net.onelitefeather.ducula.client.render.slice.PointRenderSlice;
import net.onelitefeather.ducula.client.render.slice.PolygonRenderSlice;
import net.onelitefeather.ducula.client.render.slice.ShapeRenderSlice;
import net.onelitefeather.ducula.client.service.RegionStoreService;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.shape.CuboidShape;
import net.onelitefeather.ducula.region.shape.PointShape;
import net.onelitefeather.ducula.region.shape.PolygonShape;
import net.onelitefeather.ducula.region.shape.Shape;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * World renderer that submits custom geometries for active regions.
 * Rendering logic for concrete shapes is delegated to modular {@link ShapeRenderSlice} instances.
 *
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
public class RegionRenderer {

    private final RegionStoreService regionStore;
    private final Map<Class<? extends Shape>, ShapeRenderSlice<?>> renderSlices = new ConcurrentHashMap<>();
    private boolean enabled;

    public RegionRenderer(RegionStoreService regionStore) {
        this.regionStore = regionStore;
        this.enabled = true;

        registerSlice(CuboidShape.class, new CuboidRenderSlice());
        registerSlice(PolygonShape.class, new PolygonRenderSlice());
        registerSlice(PointShape.class, new PointRenderSlice());
    }

    /**
     * Registers a custom {@link ShapeRenderSlice} for a specific shape class.
     *
     * @param shapeClass the shape class
     * @param slice the render slice
     * @param <T> the shape type
     */
    public <T extends Shape> void registerSlice(Class<T> shapeClass, ShapeRenderSlice<T> slice) {
        this.renderSlices.put(shapeClass, slice);
    }

    /**
     * Unregisters a render slice.
     *
     * @param shapeClass the shape class to unregister
     */
    public void unregisterSlice(Class<? extends Shape> shapeClass) {
        this.renderSlices.remove(shapeClass);
    }

    /**
     * Returns the registered {@link ShapeRenderSlice} for the given shape class.
     *
     * @param shapeClass the shape class
     * @param <T> the shape type
     * @return the render slice, or null if none registered
     */
    @SuppressWarnings("unchecked")
    public <T extends Shape> @Nullable ShapeRenderSlice<T> getSlice(Class<T> shapeClass) {
        return (ShapeRenderSlice<T>) this.renderSlices.get(shapeClass);
    }

    /**
     * Registers the custom render method into the {@link LevelRenderEvents}.
     */
    public void register() {
        LevelRenderEvents.COLLECT_SUBMITS.register(this::render);
    }

    private void render(LevelRenderContext context) {
        if (!enabled || regionStore.size() == 0) {
            return;
        }

        SubmitNodeCollector collector = context.submitNodeCollector();
        PoseStack poseStack = context.poseStack();
        if (collector == null || poseStack == null) {
            return;
        }

        var cameraState = context.levelState().cameraRenderState;
        if (cameraState == null || cameraState.pos == null) {
            return;
        }

        Vec3 cameraPos = cameraState.pos;
        Collection<Region> regions = regionStore.getAll();

        poseStack.pushPose();
        poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        // Submit wireframe outlines
        collector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, consumer) -> {
            for (Region region : regions) {
                renderRegionOutline(pose, consumer, region);
            }
        });

        // Submit translucent filled faces
        collector.submitCustomGeometry(poseStack, RenderTypes.debugFilledBox(), (pose, consumer) -> {
            for (Region region : regions) {
                renderRegionFaces(pose, consumer, region);
            }
        });

        poseStack.popPose();
    }

    @SuppressWarnings("unchecked")
    public <T extends Shape> void renderRegionOutline(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region
    ) {
        Shape shape = region.shape();
        ShapeRenderSlice<T> slice = (ShapeRenderSlice<T>) this.renderSlices.get(shape.getClass());
        if (slice != null) {
            slice.renderOutline(pose, consumer, region, (T) shape);
        }
    }

    @SuppressWarnings("unchecked")
    public <T extends Shape> void renderRegionFaces(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            Region region
    ) {
        Shape shape = region.shape();
        ShapeRenderSlice<T> slice = (ShapeRenderSlice<T>) this.renderSlices.get(shape.getClass());
        if (slice != null) {
            slice.renderFaces(pose, consumer, region, (T) shape);
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}

package net.onelitefeather.ducula.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.fabricmc.fabric.impl.client.rendering.level.LevelRenderContextImpl;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import net.onelitefeather.ducula.client.render.slice.CuboidRender;
import net.onelitefeather.ducula.client.render.slice.CustomRender;
import net.onelitefeather.ducula.client.render.slice.PointRender;
import net.onelitefeather.ducula.client.render.slice.PolygonRender;
import net.onelitefeather.ducula.client.render.slice.ShapeRender;
import net.onelitefeather.ducula.client.service.RegionStoreService;
import net.onelitefeather.ducula.region.Region;
import net.onelitefeather.ducula.region.shape.CuboidShape;
import net.onelitefeather.ducula.region.shape.CustomShape;
import net.onelitefeather.ducula.region.shape.PointShape;
import net.onelitefeather.ducula.region.shape.PolygonShape;
import net.onelitefeather.ducula.region.shape.Shape;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * World renderer that submits custom geometries for active regions.
 * Rendering logic for concrete shapes is delegated to modular {@link ShapeRender} instances.
 *
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
public class RegionRenderer {

    private final RegionStoreService regionStore;
    private final Map<Class<? extends Shape>, ShapeRender<?>> renderSlices = new ConcurrentHashMap<>();
    private boolean enabled;

    public RegionRenderer(RegionStoreService regionStore) {
        this.regionStore = regionStore;
        this.enabled = true;

        registerSlice(CuboidShape.class, new CuboidRender());
        registerSlice(PolygonShape.class, new PolygonRender());
        registerSlice(PointShape.class, new PointRender());
        registerSlice(CustomShape.class, new CustomRender());
    }

    /**
     * Registers a custom {@link ShapeRender} for a specific shape class.
     *
     * @param shapeClass the shape class
     * @param slice the render slice
     * @param <T> the shape type
     */
    public <T extends Shape> void registerSlice(Class<T> shapeClass, ShapeRender<T> slice) {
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
     * Returns the registered {@link ShapeRender} for the given shape class.
     *
     * @param shapeClass the shape class
     * @param <T> the shape type
     * @return the render slice, or null if none registered
     */
    @SuppressWarnings("unchecked")
    public <T extends Shape> @Nullable ShapeRender<T> getSlice(Class<T> shapeClass) {
        return (ShapeRender<T>) this.renderSlices.get(shapeClass);
    }

    /**
     * Registers the custom render method into the {@link LevelRenderEvents}.
     */
    public void register() {
        LevelRenderEvents.COLLECT_SUBMITS.register(this::render);
    }

    private void render(LevelSubmitContext context) {
        if (!enabled || regionStore.size() == 0) {
            return;
        }

        SubmitNodeCollector collector = context.submitNodeCollector();
        PoseStack poseStack = context.poseStack();
        if (collector == null || poseStack == null) {
            return;
        }

        CameraRenderState cameraState = context.levelState().cameraRenderState;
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

        submitLabels(collector, poseStack, regions, cameraState);

        poseStack.popPose();
    }

    private void submitLabels(
            SubmitNodeCollector collector,
            PoseStack poseStack,
            Collection<Region> regions,
            CameraRenderState cameraState
    ) {
        for (Region region : regions) {
            String label = region.label();
            if (label == null || region.shape() == null) {
                continue;
            }
            Vec3 anchor = RegionLabels.anchor(region.shape());
            if (anchor == null || !RegionLabels.isNearby(anchor, cameraState.pos)) {
                continue;
            }
            collector.submitNameTag(poseStack, anchor, 0, Component.literal(label), true, LightCoordsUtil.FULL_BRIGHT, cameraState);
        }
    }

    public void renderRegionOutline(PoseStack.Pose pose, VertexConsumer consumer, Region region) {
        withSlice(region, (slice, reg, shape) -> slice.renderOutline(pose, consumer, reg, shape));
    }

    public void renderRegionFaces(PoseStack.Pose pose, VertexConsumer consumer, Region region) {
        withSlice(region, (slice, reg, shape) -> slice.renderFaces(pose, consumer, reg, shape));
    }

    @SuppressWarnings("unchecked")
    private <T extends Shape> void withSlice(Region region, SliceConsumer<T> action) {
        Shape shape = region.shape();
        if (shape == null) {
            return;
        }
        ShapeRender<T> slice = (ShapeRender<T>) this.renderSlices.get(shape.getClass());
        if (slice != null) {
            action.accept(slice, region, (T) shape);
        }
    }

    @FunctionalInterface
    private interface SliceConsumer<T extends Shape> {
        void accept(ShapeRender<T> slice, Region region, T shape);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}

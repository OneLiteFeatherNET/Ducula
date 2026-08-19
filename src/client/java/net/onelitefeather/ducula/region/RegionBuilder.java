package net.onelitefeather.ducula.region;

import net.onelitefeather.ducula.region.shape.Shape;
import net.onelitefeather.ducula.region.type.RegionType;

import java.awt.*;
import java.util.UUID;

public final class RegionBuilder implements Region.Builder {
    
    private final RegionType type;
    private UUID id;
    private Color color;
    private Shape shape;

    public RegionBuilder(RegionType type) {
        this.type = type;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Region.Builder id(UUID id) {
        this.id = id;
        return this;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Region.Builder color(Color color) {
        this.color = color;
        return this;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Region.Builder shape(Shape shape) {
        this.shape = shape;
        return this;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Region build() {
        return new DuculaRegion(id, type, color, shape);
    }
}

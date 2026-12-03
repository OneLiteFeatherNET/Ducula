package net.onelitefeather.ducula.region;

import net.onelitefeather.ducula.region.shape.Shape;
import net.onelitefeather.ducula.region.type.RegionType;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.UUID;

public final class RegionBuilder implements Region.Builder {
    
    private final RegionType type;
    private UUID id;
    private Color color;
    private Shape shape;
    private @Nullable String label;
    private byte flags;
    private long highlightChangedAt;
    private @Nullable UUID parentId;
    private boolean parentHighlighted;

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
    public Region.Builder label(@Nullable String label) {
        this.label = label;
        return this;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Region.Builder flags(byte flags) {
        this.flags = flags;
        return this;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Region.Builder highlightChangedAt(long highlightChangedAt) {
        this.highlightChangedAt = highlightChangedAt;
        return this;
    }

    @Override
    public Region.Builder parentId(@Nullable UUID parentId) {
        this.parentId = parentId;
        return this;
    }

    @Override
    public Region.Builder parentHighlighted(boolean parentHighlighted) {
        this.parentHighlighted = parentHighlighted;
        return this;
    }

    @Override
    public Region build() {
        return new DuculaRegion(id, type, color, shape, label, flags, highlightChangedAt, parentId, parentHighlighted);
    }
}

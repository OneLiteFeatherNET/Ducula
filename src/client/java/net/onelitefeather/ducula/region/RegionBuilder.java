package net.onelitefeather.ducula.region;

import net.onelitefeather.ducula.region.shape.Shape;
import net.onelitefeather.ducula.region.type.RegionType;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.UUID;

public final class RegionBuilder implements Region.Builder {
    
    private final RegionType type;
    private UUID id;
    private Color color;
    private Shape shape;

    public RegionBuilder(@NotNull RegionType type) {
        this.type = type;
    }

    @Override
    public @NotNull Region.Builder id(@NotNull UUID id) {
        this.id = id;
        return this;
    }

    @Override
    public @NotNull Region.Builder color(@NotNull Color color) {
        this.color = color;
        return this;
    }

    @Override
    public @NotNull Region.Builder shape(@NotNull Shape shape) {
        this.shape = shape;
        return this;
    }

    public @NotNull Region build() {
        return new DuculaRegion(id, type, color, shape);
    }
}

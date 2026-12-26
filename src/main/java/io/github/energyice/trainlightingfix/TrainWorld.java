package io.github.energyice.trainlightingfix;

import java.util.function.Supplier;

//Added to Create's virtual world, see VirtualRenderWorldMixin. builder: null turns train light off.
public interface TrainWorld {
    void trainlightingfix$light(Supplier<LightMap> builder);
}

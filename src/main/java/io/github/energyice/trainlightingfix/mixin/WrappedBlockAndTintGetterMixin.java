package io.github.energyice.trainlightingfix.mixin;

import com.simibubi.create.foundation.utility.worldWrappers.WrappedBlockAndTintGetter;
import io.github.energyice.trainlightingfix.LightMap;
import io.github.energyice.trainlightingfix.LitView;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.LightLayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

//Create wraps the train's world for Flywheel. The wrapper reads light past the world (from its light engine), so
// it is pointed back at it.
@Mixin(WrappedBlockAndTintGetter.class)
public abstract class WrappedBlockAndTintGetterMixin implements BlockAndTintGetter, LitView {
    @Shadow(remap = false)
    @Final
    protected BlockAndTintGetter wrapped;

    @Override
    public int getBrightness(LightLayer layer, BlockPos pos) {
        return wrapped.getBrightness(layer, pos);
    }

    @Override
    public LightMap trainLight() {
        return wrapped instanceof LitView view ? view.trainLight() : null;
    }
}

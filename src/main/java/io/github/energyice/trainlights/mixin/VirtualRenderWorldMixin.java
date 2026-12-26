package io.github.energyice.trainlights.mixin;

import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import io.github.energyice.trainlights.LightMap;
import io.github.energyice.trainlights.LitView;
import io.github.energyice.trainlights.TrainWorld;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

//A train's virtual world answers block light from its LightMap: block entities and anything else that asks
@Mixin(VirtualRenderWorld.class)
public abstract class VirtualRenderWorldMixin implements LitView, TrainWorld {
    @Shadow(remap = false)
    private int externalPackedLight;
    //Null until a train is attached. Asked from Flywheel's threads too.
    @Unique
    private volatile Supplier<LightMap> trainlights$builder;
    @Unique
    private volatile LightMap trainlights$map;

    @Override
    public void trainlights$light(Supplier<LightMap> builder) {
        trainlights$builder = builder;
        trainlights$map = null;
    }

    @Override
    public LightMap trainLight() {
        LightMap map = trainlights$map;
        Supplier<LightMap> builder = trainlights$builder;
        if (map == null && builder != null) trainlights$map = map = builder.get();
        return map;
    }

    //LevelReader.getBrightness by its runtime name, the mapping of Create's override can't be looked up
    @Inject(method = "m_45517_", at = @At("HEAD"), cancellable = true, remap = false)
    private void trainlights$brightness(LightLayer layer, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (layer != LightLayer.BLOCK) return;
        LightMap map = trainLight();
        if (map != null) {
            cir.setReturnValue(Math.max(map.light(pos.getX(), pos.getY(), pos.getZ()), LightTexture.block(externalPackedLight)));
        }
    }
}

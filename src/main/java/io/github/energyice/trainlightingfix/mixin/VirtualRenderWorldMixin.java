package io.github.energyice.trainlightingfix.mixin;

import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import io.github.energyice.trainlightingfix.LightMap;
import io.github.energyice.trainlightingfix.LitView;
import io.github.energyice.trainlightingfix.TrainWorld;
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
    private volatile Supplier<LightMap> trainlightingfix$builder;
    @Unique
    private volatile LightMap trainlightingfix$map;

    @Override
    public void trainlightingfix$light(Supplier<LightMap> builder) {
        trainlightingfix$builder = builder;
        trainlightingfix$map = null;
    }

    @Override
    public LightMap trainLight() {
        LightMap map = trainlightingfix$map;
        Supplier<LightMap> builder = trainlightingfix$builder;
        if (map == null && builder != null) trainlightingfix$map = map = builder.get();
        return map;
    }

    //LevelReader.getBrightness by its runtime name, the mapping of Create's override can't be looked up
    @Inject(method = "m_45517_", at = @At("HEAD"), cancellable = true, remap = false)
    private void trainlightingfix$brightness(LightLayer layer, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (layer != LightLayer.BLOCK) return;
        LightMap map = trainLight();
        if (map != null) {
            cir.setReturnValue(Math.max(map.light(pos.getX(), pos.getY(), pos.getZ()), LightTexture.block(externalPackedLight)));
        }
    }
}

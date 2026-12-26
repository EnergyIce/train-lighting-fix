package io.github.energyice.trainlights.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.energyice.trainlights.LightMap;
import io.github.energyice.trainlights.LitView;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

//Where every tesselated block's quads get their light: Flywheel's carriages, Create's without it (shaders) and
// Distant Trains'. Only levels that are a LitView change. Shaders read the same values.
@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererMixin {
    @ModifyVariable(method = "putQuadData", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int trainlights$corner0(int light, BlockAndTintGetter level, BlockState state, BlockPos pos, VertexConsumer consumer,
                                    PoseStack.Pose pose, BakedQuad quad) {
        return trainlights$light(light, level, state, pos, quad);
    }

    @ModifyVariable(method = "putQuadData", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int trainlights$corner1(int light, BlockAndTintGetter level, BlockState state, BlockPos pos, VertexConsumer consumer,
                                    PoseStack.Pose pose, BakedQuad quad) {
        return trainlights$light(light, level, state, pos, quad);
    }

    @ModifyVariable(method = "putQuadData", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private int trainlights$corner2(int light, BlockAndTintGetter level, BlockState state, BlockPos pos, VertexConsumer consumer,
                                    PoseStack.Pose pose, BakedQuad quad) {
        return trainlights$light(light, level, state, pos, quad);
    }

    @ModifyVariable(method = "putQuadData", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private int trainlights$corner3(int light, BlockAndTintGetter level, BlockState state, BlockPos pos, VertexConsumer consumer,
                                    PoseStack.Pose pose, BakedQuad quad) {
        return trainlights$light(light, level, state, pos, quad);
    }

    private static int trainlights$light(int light, BlockAndTintGetter level, BlockState state, BlockPos pos, BakedQuad quad) {
        if (!(level instanceof LitView view)) return light;
        LightMap map = view.trainLight();
        return map == null ? light : LitView.quad(map, level, state, pos, quad.getDirection(), light);
    }
}

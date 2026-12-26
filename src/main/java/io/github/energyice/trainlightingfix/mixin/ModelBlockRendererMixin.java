package io.github.energyice.trainlightingfix.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.energyice.trainlightingfix.LightMap;
import io.github.energyice.trainlightingfix.LitView;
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
    private int trainlightingfix$corner0(int light, BlockAndTintGetter level, BlockState state, BlockPos pos, VertexConsumer consumer,
                                    PoseStack.Pose pose, BakedQuad quad) {
        return trainlightingfix$light(light, level, state, pos, quad);
    }

    @ModifyVariable(method = "putQuadData", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int trainlightingfix$corner1(int light, BlockAndTintGetter level, BlockState state, BlockPos pos, VertexConsumer consumer,
                                    PoseStack.Pose pose, BakedQuad quad) {
        return trainlightingfix$light(light, level, state, pos, quad);
    }

    @ModifyVariable(method = "putQuadData", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private int trainlightingfix$corner2(int light, BlockAndTintGetter level, BlockState state, BlockPos pos, VertexConsumer consumer,
                                    PoseStack.Pose pose, BakedQuad quad) {
        return trainlightingfix$light(light, level, state, pos, quad);
    }

    @ModifyVariable(method = "putQuadData", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private int trainlightingfix$corner3(int light, BlockAndTintGetter level, BlockState state, BlockPos pos, VertexConsumer consumer,
                                    PoseStack.Pose pose, BakedQuad quad) {
        return trainlightingfix$light(light, level, state, pos, quad);
    }

    private static int trainlightingfix$light(int light, BlockAndTintGetter level, BlockState state, BlockPos pos, BakedQuad quad) {
        if (!(level instanceof LitView view)) return light;
        LightMap map = view.trainLight();
        return map == null ? light : LitView.quad(map, level, state, pos, quad.getDirection(), light);
    }
}

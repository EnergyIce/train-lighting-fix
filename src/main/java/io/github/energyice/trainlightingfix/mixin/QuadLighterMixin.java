package io.github.energyice.trainlightingfix.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.energyice.trainlightingfix.LightMap;
import io.github.energyice.trainlightingfix.LitView;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.lighting.QuadLighter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//The same as ModelBlockRendererMixin for Forge's own light pipeline (experimentalForgeLightPipelineEnabled in
// forge-client.toml), which never calls putQuadData
@Mixin(value = QuadLighter.class, remap = false)
public abstract class QuadLighterMixin {
    @Shadow
    private BlockAndTintGetter level;
    @Shadow
    private BlockPos pos;
    @Shadow
    private BlockState state;
    @Shadow
    @Final
    private int[] lightmap;

    @Inject(method = "process", at = @At(value = "INVOKE", remap = true,
            target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;putBulkData(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/renderer/block/model/BakedQuad;[FFFF[IIZ)V"))
    private void trainlightingfix$light(VertexConsumer consumer, PoseStack.Pose pose, BakedQuad quad, int overlay, CallbackInfo ci) {
        if (!(level instanceof LitView view)) return;
        LightMap map = view.trainLight();
        if (map == null) return;
        for (int i = 0; i < lightmap.length; i++) {
            lightmap[i] = LitView.quad(map, level, state, pos, quad.getDirection(), lightmap[i]);
        }
    }
}

package io.github.energyice.trainlightingfix;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

//A carriage being tesselated. trainLight is null when it isn't one (other contraptions).
public interface LitView {
    LightMap trainLight();

    //The packed light of a quad, sky light as it was
    static int quad(LightMap map, BlockAndTintGetter level, BlockState state, BlockPos pos, BakedQuad quad, int packed) {
        Direction face = quad.getDirection();
        int block = map.quad(pos.getX(), pos.getY(), pos.getZ(), face.getStepX(), face.getStepY(), face.getStepZ(),
                packed & 0xFFFF, Carriages.isOpaque(level, state, pos), Carriages.texture(quad));
        return packed & 0xFFFF0000 | block;
    }
}

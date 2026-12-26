package io.github.energyice.trainlightingfix;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

//A carriage being tesselated. trainLight is null when it isn't one (other contraptions).
public interface LitView {
    LightMap trainLight();

    //The packed light of a quad, sky light as it was
    static int quad(LightMap map, BlockAndTintGetter level, BlockState state, BlockPos pos, Direction face, int packed) {
        int block = map.quad(pos.getX(), pos.getY(), pos.getZ(), face.getStepX(), face.getStepY(), face.getStepZ(),
                packed & 0xFFFF, Carriages.emission(level, state, pos), Carriages.isWindow(state) ? Config.windows() : 0, Carriages.isOpaque(level, state, pos));
        return packed & 0xFFFF0000 | block;
    }
}

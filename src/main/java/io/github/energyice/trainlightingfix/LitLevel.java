package io.github.energyice.trainlightingfix;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;

import java.util.function.ToIntFunction;

//A carriage Distant Trains tesselates, with its own block light. As a ToIntFunction: the light a block shows to the
// outside, for the detail levels too small to have walls.
record LitLevel(BlockAndTintGetter level, LightMap map) implements BlockAndTintGetter, LitView, ToIntFunction<BlockPos> {
    @Override
    public LightMap trainLight() {
        return map;
    }

    @Override
    public int applyAsInt(BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        int emission = Carriages.emission(level, state, pos);
        if (emission > 0) return Math.min(15, emission);
        return Carriages.isWindow(state) ? Math.round(map.behind(pos.getX(), pos.getY(), pos.getZ()) * Config.windows()) : 0;
    }

    @Override
    public int getBrightness(LightLayer layer, BlockPos pos) {
        return layer == LightLayer.BLOCK ? map.light(pos.getX(), pos.getY(), pos.getZ()) : level.getBrightness(layer, pos);
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return level.getBlockState(pos);
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return level.getFluidState(pos);
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        return level.getBlockEntity(pos);
    }

    @Override
    public float getShade(Direction direction, boolean shade) {
        return level.getShade(direction, shade);
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return level.getLightEngine();
    }

    @Override
    public int getBlockTint(BlockPos pos, ColorResolver resolver) {
        return level.getBlockTint(pos, resolver);
    }

    @Override
    public int getHeight() {
        return level.getHeight();
    }

    @Override
    public int getMinBuildHeight() {
        return level.getMinBuildHeight();
    }
}

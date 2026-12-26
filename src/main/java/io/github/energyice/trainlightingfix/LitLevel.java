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
        int emission = map.emission(pos.getX(), pos.getY(), pos.getZ());
        if (emission > 0) {
            return !map.partlyLamp(pos.getX(), pos.getY(), pos.getZ()) || Carriages.lampShowsOutside(level, map, pos) ? emission : 0;
        }
        //Too small to see through: a window shows the light behind it
        return Carriages.isWindow(level.getBlockState(pos)) ? map.behind(pos.getX(), pos.getY(), pos.getZ()) : 0;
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

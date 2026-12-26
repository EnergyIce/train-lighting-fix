package io.github.energyice.trainlightingfix;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;
import net.minecraftforge.registries.ForgeRegistries;

//A carriage's blocks as a LightMap
public final class Carriages {
    private static final Logger LOGGER = LogUtils.getLogger();
    //For blocks that are windows but don't look like glass to the checks below
    private static final TagKey<net.minecraft.world.level.block.Block> WINDOWS =
            BlockTags.create(new ResourceLocation("trainlightingfix", "windows"));

    private static final Pattern LAMP = Pattern.compile("lamp|light_|_light|lantern|illumin");

    private Carriages() {}

    public static LightMap lightMap(BlockAndTintGetter level, Iterable<BlockPos> positions) {
        List<LightMap.Cell> cells = new ArrayList<>();
        //Each lamp's block with its light level (0: the game says it gives none), for the log
        Map<String, Integer> lamps = new TreeMap<>();
        for (BlockPos pos : positions) {
            BlockState state = level.getBlockState(pos);
            String name = String.valueOf(ForgeRegistries.BLOCKS.getKey(state.getBlock()));
            boolean covers;
            try {
                covers = !state.getCollisionShape(level, pos).isEmpty() || !state.getShape(level, pos).isEmpty();
            } catch (RuntimeException e) {
                //A modded shape that needs the real world
                covers = !state.isAir();
            }
            int emission = emission(level, state, pos, name);
            if (emission > 0 || LAMP.matcher(name).find()) lamps.merge(name + " at " + emission, 1, Integer::sum);
            cells.add(new LightMap.Cell(pos.getX(), pos.getY(), pos.getZ(), covers, isOpaque(level, state, pos), Math.min(15, emission)));
        }
        LightMap map = new LightMap(cells);
        LOGGER.info("Carriage of {} blocks, {} cells inside, lamps: {}", cells.size(), map.insideCells(), lamps);
        return map;
    }

    private static int emission(BlockAndTintGetter level, BlockState state, BlockPos pos, String name) {
        int emission;
        try {
            emission = state.getLightEmission(level, pos);
        } catch (RuntimeException e) {
            //A modded block that needs the real world
            emission = state.getLightEmission();
        }
        if (emission == 0 && name.contains("copycat")) {
            BlockEntity copycat = level.getBlockEntity(pos);
            if (copycat != null) emission = materialEmission(copycat);
        }
        return emission;
    }

    //The brightest block a copycat imitates, read from its data. Copycats+ asks a store kept per world object for it,
    // which knows nothing in a train's world: a lamp in a copycat gave no light on a train.
    private static int materialEmission(BlockEntity copycat) {
        CompoundTag data;
        try {
            data = copycat.saveWithoutMetadata();
        } catch (RuntimeException e) {
            return 0;
        }
        //One material, or one per part
        int emission = emission(data.getCompound("Material"));
        CompoundTag parts = data.getCompound("material_data");
        for (String part : parts.getAllKeys()) {
            emission = Math.max(emission, emission(parts.getCompound(part).getCompound("material")));
        }
        return emission;
    }

    private static int emission(CompoundTag material) {
        if (material.isEmpty()) return 0;
        return NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), material).getLightEmission();
    }

    static boolean isWindow(BlockState state) {
        return state.is(Tags.Blocks.GLASS) || state.is(Tags.Blocks.GLASS_PANES) || state.is(WINDOWS)
                || !state.canOcclude() && state.getSoundType() == SoundType.GLASS;
    }

    static boolean isOpaque(BlockAndTintGetter level, BlockState state, BlockPos pos) {
        try {
            return state.canOcclude() && state.isCollisionShapeFullBlock(level, pos);
        } catch (RuntimeException e) {
            return state.canOcclude();
        }
    }
}

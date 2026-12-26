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
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraftforge.client.model.data.ModelData;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import net.minecraftforge.registries.ForgeRegistries;

//A carriage's blocks as a LightMap
public final class Carriages {
    private static final Logger LOGGER = LogUtils.getLogger();
    //For blocks that are windows but don't look like glass to the checks below
    private static final TagKey<net.minecraft.world.level.block.Block> WINDOWS =
            BlockTags.create(new ResourceLocation("trainlightingfix", "windows"));

    private static final Pattern LAMP = Pattern.compile("lamp|light_|_light|lantern|illumin");

    //Every side a model has quads for, null: the ones never culled
    private static final Direction[] SIDES = {null, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};

    private static final Map<BlockState, Set<ResourceLocation>> TEXTURES = new ConcurrentHashMap<>();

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
            int emission = emission(level, state, pos);
            Set<ResourceLocation> lampTextures = null;
            if (name.contains("copycat") || name.startsWith("framedblocks:")) {
                List<BlockState> materials = materials(level, pos);
                int brightest = materials.stream().mapToInt(BlockState::getLightEmission).max().orElse(0);
                if (brightest > 0) {
                    emission = brightest;
                    lampTextures = lampTextures(materials);
                }
            }
            if (emission > 0 || LAMP.matcher(name).find()) lamps.merge(name + " at " + emission, 1, Integer::sum);
            cells.add(new LightMap.Cell(pos.getX(), pos.getY(), pos.getZ(), covers, isOpaque(level, state, pos), Math.min(15, emission), lampTextures));
        }
        LightMap map = new LightMap(cells);
        LOGGER.debug("Carriage of {} blocks, {} cells inside, lamps: {}", cells.size(), map.insideCells(), lamps);
        return map;
    }

    private static int emission(BlockAndTintGetter level, BlockState state, BlockPos pos) {
        try {
            return state.getLightEmission(level, pos);
        } catch (RuntimeException e) {
            //A modded block that needs the real world
            return state.getLightEmission();
        }
    }

    //The blocks a copycat or framed block imitates, one or one per part, read from its data. Copycats+ asks a store kept per world
    // object for them, which knows nothing in a train's world: a lamp in a copycat gave no light on a train.
    private static List<BlockState> materials(BlockAndTintGetter level, BlockPos pos) {
        List<BlockState> materials = new ArrayList<>();
        BlockEntity copycat = level.getBlockEntity(pos);
        if (copycat == null) return materials;
        CompoundTag data;
        try {
            data = copycat.saveWithoutMetadata();
        } catch (RuntimeException e) {
            return materials;
        }
        if (data.contains("camo")) {
            //Glowstone dust makes the whole framed block a lamp
            if (data.getBoolean("glowing")) return materials;
            //An empty part stays in the list as air: it is no lamp
            for (String part : new String[]{"camo", "camo_two"}) {
                if (data.contains(part)) materials.add(state(data.getCompound(part).getCompound("state")));
            }
            return materials;
        }
        add(materials, data.getCompound("Material"));
        CompoundTag parts = data.getCompound("material_data");
        for (String part : parts.getAllKeys()) add(materials, parts.getCompound(part).getCompound("material"));
        return materials;
    }

    private static void add(List<BlockState> materials, CompoundTag material) {
        if (material.isEmpty()) return;
        BlockState state = state(material);
        if (!state.isAir()) materials.add(state);
    }

    private static BlockState state(CompoundTag tag) {
        return NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag);
    }

    //The textures of the materials that give light, null if all of them do
    private static Set<ResourceLocation> lampTextures(List<BlockState> materials) {
        if (materials.stream().allMatch(material -> material.getLightEmission() > 0)) return null;
        Set<ResourceLocation> textures = new HashSet<>();
        for (BlockState material : materials) {
            if (material.getLightEmission() > 0) textures.addAll(TEXTURES.computeIfAbsent(material, Carriages::textures));
        }
        return textures;
    }

    private static Set<ResourceLocation> textures(BlockState material) {
        Set<ResourceLocation> textures = new HashSet<>();
        RandomSource random = RandomSource.create(0);
        var model = Minecraft.getInstance().getBlockRenderer().getBlockModel(material);
        for (Direction side : SIDES) {
            for (BakedQuad quad : model.getQuads(material, side, random, ModelData.EMPTY, null)) textures.add(texture(quad));
        }
        return textures;
    }

    //By name: Copycats+ gives every quad of a copycat with several materials a sprite object of its own
    static ResourceLocation texture(BakedQuad quad) {
        return quad.getSprite().contents().name();
    }

    //Whether a lamp part of a block with several materials can be seen from outside, not only from inside the carriage
    static boolean lampShowsOutside(BlockAndTintGetter level, LightMap map, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        var model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        RandomSource random = RandomSource.create(0);
        try {
            ModelData data = model.getModelData(level, pos, state, blockEntity == null ? ModelData.EMPTY : blockEntity.getModelData());
            for (RenderType layer : model.getRenderTypes(state, random, data)) {
                for (Direction side : SIDES) {
                    for (BakedQuad quad : model.getQuads(state, side, random, data, layer)) {
                        Direction face = quad.getDirection();
                        if (map.lampOutside(pos.getX(), pos.getY(), pos.getZ(), face.getStepX(), face.getStepY(), face.getStepZ(),
                                texture(quad))) return true;
                    }
                }
            }
        } catch (RuntimeException e) {
            //A modded model that needs the real world
            return true;
        }
        return false;
    }

    //A resource reload can change the models
    static void clearTextures() {
        TEXTURES.clear();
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

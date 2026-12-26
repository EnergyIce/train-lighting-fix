package io.github.energyice.trainlightingfix;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

//The block light of one carriage, in its own block coordinates. Lamps light the inside of the carriage and nothing
// else: a cell is inside when the carriage has something above it, below it and on both sides of it. Everything
// outside is dark, whatever gets through windows and gaps in the game.
public final class LightMap {
    //covers: has a shape, so it closes the carriage off. opaque: a full block light doesn't pass. emission: 0-15.
    //lampTextures: for a block only partly a lamp (copycat or framed block parts), the textures of the lamp parts, else null
    public record Cell(int x, int y, int z, boolean covers, boolean opaque, int emission, Set<?> lampTextures) {
        public Cell(int x, int y, int z, boolean covers, boolean opaque, int emission) {
            this(x, y, z, covers, opaque, emission, null);
        }
    }

    private static final int[][] SIDES = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

    private final int[] min = new int[3], size = new int[3];
    private final boolean[] inside, covered;
    private final byte[] light, emission;
    private final Map<Integer, Set<?>> lampTextures = new HashMap<>();

    public LightMap(List<Cell> cells) {
        int[] max = {Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
        int[] low = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE};
        for (Cell cell : cells) {
            int[] at = {cell.x, cell.y, cell.z};
            for (int i = 0; i < 3; i++) {
                low[i] = Math.min(low[i], at[i]);
                max[i] = Math.max(max[i], at[i]);
            }
        }
        for (int i = 0; i < 3; i++) {
            min[i] = cells.isEmpty() ? 0 : low[i];
            size[i] = cells.isEmpty() ? 0 : max[i] - low[i] + 1;
        }
        inside = new boolean[size[0] * size[1] * size[2]];
        covered = new boolean[inside.length];
        light = new byte[inside.length];
        emission = new byte[inside.length];

        //A carriage is longer than it is wide, the sides are across the shorter axis
        int across = size[0] >= size[2] ? 2 : 0, along = 2 - across;
        //First and last covering cell of every column upwards and every row across
        Map<Long, int[]> columns = new HashMap<>(), rows = new HashMap<>();
        boolean[] opaque = new boolean[inside.length];
        for (Cell cell : cells) {
            int[] at = {cell.x, cell.y, cell.z};
            if (cell.opaque) opaque[index(cell.x, cell.y, cell.z)] = true;
            if (!cell.covers) continue;
            covered[index(cell.x, cell.y, cell.z)] = true;
            extend(columns, key(cell.x, cell.z), cell.y);
            extend(rows, key(cell.y, at[along]), at[across]);
        }
        for (int x = min[0]; x < min[0] + size[0]; x++) {
            for (int y = min[1]; y < min[1] + size[1]; y++) {
                for (int z = min[2]; z < min[2] + size[2]; z++) {
                    int[] column = columns.get(key(x, z)), row = rows.get(key(y, along == 0 ? x : z));
                    int side = across == 0 ? x : z;
                    inside[index(x, y, z)] = column != null && row != null && column[0] < y && y < column[1]
                            && row[0] < side && side < row[1];
                }
            }
        }

        //Brightest lamps first, each step one level darker, only into the inside
        ArrayDeque<int[]>[] queues = new ArrayDeque[16];
        for (int i = 0; i < 16; i++) queues[i] = new ArrayDeque<>();
        for (Cell cell : cells) {
            if (cell.emission <= 0) continue;
            light[index(cell.x, cell.y, cell.z)] = (byte) cell.emission;
            emission[index(cell.x, cell.y, cell.z)] = (byte) cell.emission;
            if (cell.lampTextures != null) lampTextures.put(index(cell.x, cell.y, cell.z), cell.lampTextures);
            queues[cell.emission].add(new int[]{cell.x, cell.y, cell.z});
        }
        for (int level = 15; level > 1; level--) {
            for (int[] at : queues[level]) {
                for (int[] side : SIDES) {
                    int x = at[0] + side[0], y = at[1] + side[1], z = at[2] + side[2];
                    if (!inside(x, y, z)) continue;
                    int i = index(x, y, z);
                    if (opaque[i] || light[i] >= level - 1) continue;
                    light[i] = (byte) (level - 1);
                    queues[level - 1].add(new int[]{x, y, z});
                }
            }
        }
    }

    private static long key(int a, int b) {
        return (long) a << 32 | b & 0xFFFFFFFFL;
    }

    private static void extend(Map<Long, int[]> extents, long key, int value) {
        int[] extent = extents.computeIfAbsent(key, k -> new int[]{value, value});
        extent[0] = Math.min(extent[0], value);
        extent[1] = Math.max(extent[1], value);
    }

    private boolean contains(int x, int y, int z) {
        return x >= min[0] && y >= min[1] && z >= min[2] && x < min[0] + size[0] && y < min[1] + size[1] && z < min[2] + size[2];
    }

    private int index(int x, int y, int z) {
        return ((x - min[0]) * size[1] + y - min[1]) * size[2] + z - min[2];
    }

    public boolean inside(int x, int y, int z) {
        return contains(x, y, z) && inside[index(x, y, z)];
    }

    public int insideCells() {
        int count = 0;
        for (boolean cell : inside) if (cell) count++;
        return count;
    }

    //Block light in a cell: the inside's, or a lamp's own outside
    public int light(int x, int y, int z) {
        return contains(x, y, z) ? light[index(x, y, z)] : 0;
    }

    //The light the block in a cell gives off
    public int emission(int x, int y, int z) {
        return contains(x, y, z) ? emission[index(x, y, z)] : 0;
    }

    //Whether only some parts of the block in a cell are lamps
    public boolean partlyLamp(int x, int y, int z) {
        return contains(x, y, z) && lampTextures.containsKey(index(x, y, z));
    }

    //Whether a quad of a partly lamp block is lamp and faces away from the carriage: not its inside, not a block beside it
    public boolean lampOutside(int x, int y, int z, int dx, int dy, int dz, Object texture) {
        if (!partlyLamp(x, y, z) || !lampTextures.get(index(x, y, z)).contains(texture)) return false;
        int nx = x + dx, ny = y + dy, nz = z + dz;
        return !inside(nx, ny, nz) && !(contains(nx, ny, nz) && covered[index(nx, ny, nz)]);
    }

    //What a window shows: the brightest light inside next to it
    public int behind(int x, int y, int z) {
        int brightest = 0;
        for (int[] side : SIDES) {
            if (inside(x + side[0], y + side[1], z + side[2])) {
                brightest = Math.max(brightest, light(x + side[0], y + side[1], z + side[2]));
            }
        }
        return brightest;
    }

    //Block light (0-240) of a quad of the block at x, y, z facing dx, dy, dz. baked: what the game worked out.
    public int quad(int x, int y, int z, int dx, int dy, int dz, int baked, boolean opaque, Object texture) {
        int own = emission(x, y, z);
        if (own > 0) {
            Set<?> lamps = lampTextures.get(index(x, y, z));
            if (lamps == null || lamps.contains(texture)) return Math.max(baked, own * 16);
        }
        if (inside(x + dx, y + dy, z + dz)) {
            //Full blocks keep the smooth shading, thin ones are lit from their own dark cell, so from the one they face
            return opaque ? baked : Math.max(baked, light(x + dx, y + dy, z + dz) * 16);
        }
        //Facing outwards, or into the wall beside it: only what is inside keeps its light
        return !opaque && inside(x, y, z) ? baked : 0;
    }
}

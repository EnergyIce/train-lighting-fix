import io.github.energyice.trainlightingfix.LightMap;

import java.util.ArrayList;
import java.util.List;

//A carriage 9 long (x), 5 wide (z), 5 high: a box with a window, a lamp inside, a lamp outside and one open end
public class LightMapCheck {
    public static void main(String[] args) {
        List<LightMap.Cell> cells = new ArrayList<>();
        for (int x = 0; x < 9; x++) for (int y = 0; y < 5; y++) for (int z = 0; z < 5; z++) {
            boolean wall = y == 0 || y == 4 || z == 0 || z == 4 || x == 0;
            if (!wall) continue;
            boolean window = z == 0 && y == 2 && x == 4;
            cells.add(new LightMap.Cell(x, y, z, true, !window, 0));
        }
        cells.add(new LightMap.Cell(4, 3, 2, true, false, 15));
        cells.add(new LightMap.Cell(4, 2, 5, true, false, 14));
        LightMap map = new LightMap(cells);

        check(map.inside(4, 2, 2), "middle is inside");
        check(map.inside(8, 2, 2), "open end is inside");
        check(!map.inside(4, 2, -1), "beside the carriage is outside");
        check(!map.inside(4, 2, 5), "outside lamp is outside");
        check(map.light(4, 2, 2) == 14, "lamp lights the inside");
        check(map.light(4, 2, -1) == 0, "nothing gets through the window");
        //Outer wall, facing out
        check(map.quad(3, 2, 0, 0, 0, -1, 200, true, null) == 0, "outer wall dark");
        //Same wall from inside
        check(map.quad(3, 2, 0, 0, 0, 1, 200, true, null) == 200, "inner wall lit");
        check(map.quad(4, 2, 5, 0, 0, -1, 0, false, null) == 224, "outside lamp bright");
        //The wall next to the outside lamp
        check(map.quad(4, 2, 4, 0, 0, 1, 200, true, null) == 0, "outside lamp lights no wall");
        //A block of two copycat parts, only one of them a lamp
        LightMap parts = new LightMap(List.of(new LightMap.Cell(0, 0, 0, true, false, 15, java.util.Set.of("lamp"))));
        check(parts.quad(0, 0, 0, 0, 0, 1, 200, false, "lamp") == 240, "lamp part glows");
        check(parts.quad(0, 0, 0, 0, 0, 1, 200, false, "concrete") == 0, "other part stays dark");
        //A roof block, lamp below and concrete above, and a headlight in the front wall
        cells.removeIf(cell -> cell.x() == 4 && cell.y() == 4 && cell.z() == 2 || cell.x() == 0 && cell.y() == 2 && cell.z() == 2);
        cells.add(new LightMap.Cell(4, 4, 2, true, false, 15, java.util.Set.of("lamp")));
        cells.add(new LightMap.Cell(0, 2, 2, true, false, 15, java.util.Set.of("lamp")));
        LightMap mixed = new LightMap(cells);
        check(mixed.quad(4, 4, 2, 0, 1, 0, 240, false, "concrete") == 0, "roof over a ceiling lamp dark");
        check(mixed.quad(4, 4, 2, 0, -1, 0, 0, false, "lamp") == 240, "ceiling lamp bright");
        check(!mixed.lampOutside(4, 4, 2, 0, -1, 0, "lamp"), "ceiling lamp faces the inside");
        check(!mixed.lampOutside(4, 4, 2, 1, 0, 0, "lamp"), "ceiling lamp hidden by the next roof block");
        check(!mixed.lampOutside(4, 4, 2, 0, 1, 0, "concrete"), "the roof is no lamp");
        check(mixed.lampOutside(0, 2, 2, -1, 0, 0, "lamp"), "headlight shows outside");
        System.out.println("LightMap ok");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}

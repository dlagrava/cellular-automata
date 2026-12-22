package cellularautomata.core.ca2d;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ToolsInitializeRandomTest {

    @Test
    void initializeRandomStaysWithinProvidedValues() {
        int[][] table = new int[32][32];
        int[] values = {0, 1, 2};
        Tools.initializeRandom(table, values, 42L);

        Set<Integer> allowed = new HashSet<>();
        for (int v : values) {
            allowed.add(v);
        }
        for (int[] row : table) {
            for (int cell : row) {
                assertTrue(allowed.contains(cell), "unexpected value " + cell);
            }
        }
    }
}

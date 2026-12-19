package cellularautomata.examples;

import cellularautomata.core.ca2d.IntegerCellularAutomata2D;
import cellularautomata.core.ca2d.Setup;
import cellularautomata.core.ca2d.Tools;

/**
 * Hexagonal Game of Life on odd-r offset storage (use {@code NeighborhoodType.HEX}).
 * Birth on 2 neighbors, survival on 3 or 4 (B2/S34).
 */
public class HexLife extends IntegerCellularAutomata2D {

    public HexLife(int sizeX, int sizeY, Setup setup) {
        super(sizeX, sizeY, setup);

        int[] values = {0, 0, 0, 0, 0, 1}; // approximately 1/6 cells alive
        Tools.initializeRandom(cells, values);
    }

    @Override
    public int applyRule(int x, int y, int[] values) {
        int sum = 0;
        for (int i = 1; i < values.length; i++) {
            sum += values[i];
        }
        if (values[0] == 0) {
            return sum == 2 ? 1 : 0;
        }
        return (sum == 3 || sum == 4) ? 1 : 0;
    }
}

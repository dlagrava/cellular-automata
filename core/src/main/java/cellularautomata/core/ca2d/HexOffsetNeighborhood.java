package cellularautomata.core.ca2d;

import cellularautomata.core.OffsetNeighborhoods;

/**
 * Odd-r offset hex neighborhood (pointy-top): self + 6 neighbors.
 * Parity is on {@code y}; odd rows are shifted +½ cell in +x.
 *
 * <p>Even {@code y}: E, NE, NW, W, SW, SE relative to the lattice.
 * Odd {@code y}: same ring with the staggered offsets.
 *
 * <p>{@link #getNeighborIndices(int, int)} returns a reusable buffer valid only
 * until the next call on this instance.
 */
public class HexOffsetNeighborhood implements INeighborhood {

    private static final int[][] OFFSETS_EVEN_Y = {
            {0, 0},
            {1, 0},
            {0, -1},
            {-1, -1},
            {-1, 0},
            {-1, 1},
            {0, 1}
    };

    private static final int[][] OFFSETS_ODD_Y = {
            {0, 0},
            {1, 0},
            {1, -1},
            {0, -1},
            {-1, 0},
            {0, 1},
            {1, 1}
    };

    private final int[][] neighbors = new int[OFFSETS_EVEN_Y.length][2];

    public int[][] getNeighborIndices(int x, int y) {
        // Engine passes storage coords; pad width == radius, so y - radius is logical y.
        // Odd-r stagger must follow logical parity (same as HexRaster), not padded y.
        int[][] offsets = ((y - getRadius()) & 1) == 0 ? OFFSETS_EVEN_Y : OFFSETS_ODD_Y;
        return OffsetNeighborhoods.apply2D(x, y, offsets, neighbors);
    }

    public int getTotalNeighborNumber() {
        return OFFSETS_EVEN_Y.length;
    }

    public int getRadius() {
        return 1;
    }
}

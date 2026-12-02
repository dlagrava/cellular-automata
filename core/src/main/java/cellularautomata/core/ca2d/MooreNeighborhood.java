package cellularautomata.core.ca2d;

import cellularautomata.core.OffsetNeighborhoods;

/**
 * Moore (D2Q9) neighborhood. Neighbor order:
 * <pre>
 * 615
 * 204
 * 738
 * </pre>
 *
 * <p>{@link #getNeighborIndices(int, int)} returns a reusable buffer valid only
 * until the next call on this instance.
 *
 * @author Daniel Lagrava
 */
public class MooreNeighborhood implements INeighborhood {

    private static final int[][] OFFSETS = {
            {0, 0},
            {1, 0},
            {0, 1},
            {-1, 0},
            {0, -1},
            {1, 1},
            {-1, 1},
            {-1, -1},
            {1, -1}
    };

    private final int[][] neighbors = new int[OFFSETS.length][2];

    public int[][] getNeighborIndices(int x, int y) {
        return OffsetNeighborhoods.apply2D(x, y, OFFSETS, neighbors);
    }

    public int getTotalNeighborNumber() {
        return OFFSETS.length;
    }

    public int getRadius() {
        return 1;
    }
}

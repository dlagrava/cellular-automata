package cellularautomata.core.ca3d;

import cellularautomata.core.OffsetNeighborhoods;

/**
 * Von Neumann neighborhood in 3D: self + 6 face-adjacent cells (Manhattan radius 1).
 * Order: self, +x, -x, +y, -y, +z, -z.
 *
 * <p>{@link #getNeighborIndices(int, int, int)} returns a reusable buffer valid
 * only until the next call on this instance.
 */
public class VonNeumannNeighborhood3D implements INeighborhood3D {

    private static final int[][] OFFSETS = {
            {0, 0, 0},
            {1, 0, 0},
            {-1, 0, 0},
            {0, 1, 0},
            {0, -1, 0},
            {0, 0, 1},
            {0, 0, -1}
    };

    private final int[][] neighbors = new int[OFFSETS.length][3];

    @Override
    public int[][] getNeighborIndices(int x, int y, int z) {
        return OffsetNeighborhoods.apply3D(x, y, z, OFFSETS, neighbors);
    }

    @Override
    public int getTotalNeighborNumber() {
        return OFFSETS.length;
    }

    @Override
    public int getRadius() {
        return 1;
    }
}

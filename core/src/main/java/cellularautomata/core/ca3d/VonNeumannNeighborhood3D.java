package cellularautomata.core.ca3d;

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
        for (int i = 0; i < OFFSETS.length; i++) {
            neighbors[i][0] = x + OFFSETS[i][0];
            neighbors[i][1] = y + OFFSETS[i][1];
            neighbors[i][2] = z + OFFSETS[i][2];
        }
        return neighbors;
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

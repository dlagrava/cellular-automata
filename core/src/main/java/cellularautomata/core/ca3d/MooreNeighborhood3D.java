package cellularautomata.core.ca3d;

/**
 * Moore neighborhood in 3D: self + 26 surrounding cells (Chebyshev radius 1).
 *
 * <p>{@link #getNeighborIndices(int, int, int)} returns a reusable buffer valid
 * only until the next call on this instance. Index 0 is always the center cell.
 */
public class MooreNeighborhood3D implements INeighborhood3D {

    private static final int[][] OFFSETS = buildOffsets();

    private final int[][] neighbors = new int[OFFSETS.length][3];

    private static int[][] buildOffsets() {
        int[][] offsets = new int[27][3];
        offsets[0] = new int[]{0, 0, 0};
        int k = 1;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    offsets[k][0] = dx;
                    offsets[k][1] = dy;
                    offsets[k][2] = dz;
                    k++;
                }
            }
        }
        return offsets;
    }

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

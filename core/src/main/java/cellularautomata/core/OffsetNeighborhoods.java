package cellularautomata.core;

/**
 * Shared offset→absolute neighbor index loops for 2D and 3D neighborhoods.
 * Callers own {@code offsets} tables and reusable {@code out} buffers.
 */
public final class OffsetNeighborhoods {

    private OffsetNeighborhoods() {
    }

    /**
     * Writes {@code out[i] = {x + dx, y + dy}} for each row of {@code offsets}.
     *
     * @return {@code out} for chaining
     */
    public static int[][] apply2D(int x, int y, int[][] offsets, int[][] out) {
        for (int i = 0; i < offsets.length; i++) {
            out[i][0] = x + offsets[i][0];
            out[i][1] = y + offsets[i][1];
        }
        return out;
    }

    /**
     * Writes {@code out[i] = {x + dx, y + dy, z + dz}} for each row of {@code offsets}.
     *
     * @return {@code out} for chaining
     */
    public static int[][] apply3D(int x, int y, int z, int[][] offsets, int[][] out) {
        for (int i = 0; i < offsets.length; i++) {
            out[i][0] = x + offsets[i][0];
            out[i][1] = y + offsets[i][1];
            out[i][2] = z + offsets[i][2];
        }
        return out;
    }
}

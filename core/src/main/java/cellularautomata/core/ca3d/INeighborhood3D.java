package cellularautomata.core.ca3d;

/**
 * 3D neighborhood. Parallel to {@link INeighborhood}.
 */
public interface INeighborhood3D {

    /**
     * Neighbors of location (x, y, z). Implementations may return a reused buffer
     * valid only until the next call on the same instance — consume immediately.
     *
     * @return neighbor coordinates; row {@code k} is {@code {x, y, z}}
     */
    int[][] getNeighborIndices(int x, int y, int z);

    /**
     * @return number of neighbors (including self when the implementation includes it)
     */
    int getTotalNeighborNumber();

    /**
     * @return radius of the neighborhood (for boundary padding)
     */
    int getRadius();
}

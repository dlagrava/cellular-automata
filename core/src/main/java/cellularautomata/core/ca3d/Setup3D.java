package cellularautomata.core.ca3d;

import cellularautomata.core.BoundaryType;
import cellularautomata.core.BoundaryWiring;

/**
 * Boundary + neighborhood setup for a 3D CA. Parallel to {@link Setup}.
 */
public class Setup3D {

    private final IBoundary3D boundary;
    private final INeighborhood3D neighborhood;

    private final int realSizeX;
    private final int realSizeY;
    private final int realSizeZ;

    /**
     * @param boundaryType PERIODIC, FIXED, or REFLEXIVE
     * @param n            VONNEUMANN or MOORE
     * @param sizeX        logical size in x
     * @param sizeY        logical size in y
     * @param sizeZ        logical size in z
     * @param parameters   FIXED needs a constant value as {@code parameters[0]}
     */
    public Setup3D(BoundaryType boundaryType,
                   NeighborhoodFactory3D.NeighborhoodType n,
                   int sizeX, int sizeY, int sizeZ,
                   double... parameters) {
        neighborhood = NeighborhoodFactory3D.generate(n);

        boundary = BoundaryWiring.create(
                boundaryType,
                () -> BoundaryFactory3D.generatePeriodicBoundary(neighborhood),
                value -> BoundaryFactory3D.generateFixedBoundary(neighborhood, (int) value),
                () -> BoundaryFactory3D.generateReflexiveBoundary(neighborhood),
                parameters);

        int pad = boundary.getWidth();
        realSizeX = sizeX + 2 * pad;
        realSizeY = sizeY + 2 * pad;
        realSizeZ = sizeZ + 2 * pad;
    }

    public int getBoundaryWidth() {
        return boundary.getWidth();
    }

    public int getNeighborNumber() {
        return neighborhood.getTotalNeighborNumber();
    }

    /**
     * Neighbor coordinates for storage index (x, y, z). Buffer may be reused;
     * do not retain across calls.
     */
    public int[][] getNeighborIndices(int x, int y, int z) {
        return neighborhood.getNeighborIndices(x, y, z);
    }

    public void computeBorders(int[][][] ca) {
        boundary.computeBorders(ca);
    }

    public int getX() {
        return realSizeX;
    }

    public int getY() {
        return realSizeY;
    }

    public int getZ() {
        return realSizeZ;
    }
}

package cellularautomata.core.ca3d;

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
    public Setup3D(BoundaryFactory3D.BoundaryType boundaryType,
                   NeighborhoodFactory3D.NeighborhoodType n,
                   int sizeX, int sizeY, int sizeZ,
                   double... parameters) {
        neighborhood = NeighborhoodFactory3D.generate(n);

        switch (boundaryType) {
            case PERIODIC:
                boundary = BoundaryFactory3D.generatePeriodicBoundary(neighborhood);
                break;
            case FIXED:
                boundary = BoundaryFactory3D.generateFixedBoundary(neighborhood, (int) parameters[0]);
                break;
            case REFLEXIVE:
                boundary = BoundaryFactory3D.generateReflexiveBoundary(neighborhood);
                break;
            default:
                throw new IllegalArgumentException("Unknown Boundary Type: " + boundaryType);
        }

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
